package org.litote.mastodon.ktor.sdk.read

import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES

private const val SALT_SIZE = 16
private const val RECORD_SIZE_SIZE = 4
private const val HEADER_FIXED_SIZE = SALT_SIZE + RECORD_SIZE_SIZE + 1
private const val KEY_SIZE = 16
private const val NONCE_SIZE = 12
private const val TAG_SIZE = 16
private const val LAST_RECORD_DELIMITER: Byte = 2
private const val RECORD_DELIMITER: Byte = 1
private const val BYTE_MASK = 0xFF

/** A push message could not be decrypted: wrong keys, or a message that is not `aes128gcm`. */
public class WebPushException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/**
 * Decrypts the Web Push messages encrypted for [keys] with the standard content encoding `aes128gcm`
 * (RFC 8291 and RFC 8188), as sent by Mastodon to a subscription made with `standard = true`.
 *
 * The body of the HTTP request is the encrypted message; its `Content-Encoding` header is `aes128gcm`.
 * It works on every target, with the cryptography of the platform (ECDH, HKDF-SHA256 and AES-GCM).
 *
 * ```kotlin
 * val notification = WebPushDecryptor(keys).decryptNotification(requestBody)
 * val details = ReadSdk(config).notification(notification.notificationId)
 * ```
 */
public class WebPushDecryptor(
    private val keys: WebPushKeys,
) {
    /**
     * Decrypts a push message.
     *
     * @throws WebPushException if the message cannot be decrypted.
     */
    public suspend fun decrypt(body: ByteArray): ByteArray {
        if (body.size < HEADER_FIXED_SIZE) throw WebPushException("Push message too short")
        val salt = body.copyOfRange(0, SALT_SIZE)
        val recordSize = body.readUInt32(SALT_SIZE)
        val keyIdSize = body[SALT_SIZE + RECORD_SIZE_SIZE].toInt() and BYTE_MASK
        if (recordSize <= TAG_SIZE + 1) throw WebPushException("Invalid record size $recordSize")
        if (keyIdSize != P256_POINT_SIZE || body.size - HEADER_FIXED_SIZE < keyIdSize) {
            throw WebPushException("The key id is not the public key of the sender")
        }
        val senderKey = body.copyOfRange(HEADER_FIXED_SIZE, HEADER_FIXED_SIZE + keyIdSize)
        val ciphertext = body.copyOfRange(HEADER_FIXED_SIZE + keyIdSize, body.size)
        if (ciphertext.isEmpty()) throw WebPushException("Push message has no content")
        return catchingCryptoError {
            val (key, nonce) = contentKeys(salt, senderKey)
            decryptRecords(ciphertext, recordSize.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), key, nonce)
        }.getOrElse { e ->
            throw when (e) {
                is WebPushException -> e

                is IllegalArgumentException -> WebPushException("Push message cannot be decrypted: ${e.message}", e)

                // a wrong authentication tag, reported by the provider with its own exception
                else -> WebPushException("Push message cannot be decrypted", e)
            }
        }
    }

    /**
     * Decrypts a Mastodon push message and parses its notification.
     *
     * @throws WebPushException if the message cannot be decrypted or is not a Mastodon notification.
     */
    public suspend fun decryptNotification(body: ByteArray): PushNotification {
        val payload = decrypt(body).decodeToString()
        return try {
            PushNotification.parse(payload)
        } catch (e: IllegalArgumentException) {
            throw WebPushException("Push message is not a Mastodon notification: ${e.message}", e)
        }
    }

    /** Content encryption key and nonce base (RFC 8291 section 3.4, RFC 8188 section 2.2 and 2.3). */
    private suspend fun contentKeys(
        salt: ByteArray,
        senderKey: ByteArray,
    ): Pair<ByteArray, ByteArray> {
        val ecdhSecret = keys.privateEcKey.sharedSecretGenerator().generateSharedSecretToByteArray(senderKey.toEcdhPublicKey())
        val keyInfo = "WebPush: info\u0000".encodeToByteArray() + keys.publicPoint + senderKey
        val ikm = hkdf(salt = keys.authSecret, ikm = ecdhSecret, info = keyInfo, length = P256_FIELD_SIZE)
        val cek = hkdf(salt = salt, ikm = ikm, info = "Content-Encoding: aes128gcm\u0000".encodeToByteArray(), length = KEY_SIZE)
        val nonce = hkdf(salt = salt, ikm = ikm, info = "Content-Encoding: nonce\u0000".encodeToByteArray(), length = NONCE_SIZE)
        return cek to nonce
    }

    // The nonce of each record is derived from the keys (RFC 8188 section 2.3), not random
    @OptIn(DelicateCryptographyApi::class)
    private suspend fun decryptRecords(
        ciphertext: ByteArray,
        recordSize: Int,
        key: ByteArray,
        nonceBase: ByteArray,
    ): ByteArray {
        val cipher =
            crypto
                .get(AES.GCM)
                .keyDecoder()
                .decodeFromByteArray(AES.Key.Format.RAW, key)
                .cipher()
        // not (size + recordSize - 1) / recordSize, which overflows for a large record size
        val recordCount = ciphertext.size / recordSize + if (ciphertext.size % recordSize == 0) 0 else 1
        val plaintexts =
            (0 until recordCount).map { index ->
                val start = index * recordSize
                val record = ciphertext.copyOfRange(start, start + minOf(recordSize, ciphertext.size - start))
                if (record.size <= TAG_SIZE) throw WebPushException("Truncated record $index")
                val padded = cipher.decryptWithIv(recordNonce(nonceBase, index), record)
                unpad(padded, index == recordCount - 1, index)
            }
        val plaintext = ByteArray(plaintexts.sumOf { it.size })
        plaintexts.fold(0) { offset, record -> record.copyInto(plaintext, offset).let { offset + record.size } }
        return plaintext
    }

    /** Removes the delimiter and the zero padding at the end of a record (RFC 8188 section 2). */
    private fun unpad(
        padded: ByteArray,
        last: Boolean,
        index: Int,
    ): ByteArray {
        val delimiterIndex = padded.indexOfLast { it != 0.toByte() }
        val expected = if (last) LAST_RECORD_DELIMITER else RECORD_DELIMITER
        if (delimiterIndex < 0 || padded[delimiterIndex] != expected) {
            throw WebPushException("Invalid padding in record $index")
        }
        return padded.copyOf(delimiterIndex)
    }
}

/** Nonce of a record: the nonce base XOR the record sequence number, big-endian. */
internal fun recordNonce(
    base: ByteArray,
    index: Int,
): ByteArray {
    val nonce = base.copyOf()
    var sequence = index.toLong()
    for (i in nonce.lastIndex downTo nonce.size - Long.SIZE_BYTES) {
        nonce[i] = (nonce[i].toInt() xor (sequence and BYTE_MASK.toLong()).toInt()).toByte()
        sequence = sequence shr Byte.SIZE_BITS
    }
    return nonce
}

/** Unsigned big-endian 32-bit integer at [offset]. */
private fun ByteArray.readUInt32(offset: Int): Long =
    (0 until RECORD_SIZE_SIZE).fold(0L) { value, i -> (value shl Byte.SIZE_BITS) or (this[offset + i].toLong() and BYTE_MASK.toLong()) }
