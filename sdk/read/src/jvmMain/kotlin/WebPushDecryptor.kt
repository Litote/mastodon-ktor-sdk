package org.litote.mastodon.ktor.sdk.read

import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val SALT_SIZE = 16
private const val RECORD_SIZE_SIZE = 4
private const val HEADER_FIXED_SIZE = SALT_SIZE + RECORD_SIZE_SIZE + 1
private const val KEY_SIZE = 16
private const val NONCE_SIZE = 12
private const val TAG_SIZE = 16
private const val TAG_BITS = TAG_SIZE * 8
private const val LAST_RECORD_DELIMITER: Byte = 2
private const val RECORD_DELIMITER: Byte = 1
private const val HMAC = "HmacSHA256"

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
 * It uses only the JDK (ECDH, HMAC-SHA256 and AES-GCM), and works in a GraalVM native image.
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
    public fun decrypt(body: ByteArray): ByteArray {
        if (body.size < HEADER_FIXED_SIZE) throw WebPushException("Push message too short")
        val buffer = ByteBuffer.wrap(body)
        val salt = ByteArray(SALT_SIZE).also { buffer.get(it) }
        val recordSize = buffer.int.toLong() and 0xFFFFFFFFL
        val keyIdSize = buffer.get().toInt() and 0xFF
        if (recordSize <= TAG_SIZE + 1) throw WebPushException("Invalid record size $recordSize")
        if (keyIdSize != P256_POINT_SIZE || buffer.remaining() < keyIdSize) {
            throw WebPushException("The key id is not the public key of the sender")
        }
        val senderKey = ByteArray(keyIdSize).also { buffer.get(it) }
        val ciphertext = ByteArray(buffer.remaining()).also { buffer.get(it) }
        if (ciphertext.isEmpty()) throw WebPushException("Push message has no content")
        return try {
            val (key, nonce) = contentKeys(salt, senderKey)
            decryptRecords(ciphertext, recordSize.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), key, nonce)
        } catch (e: GeneralSecurityException) {
            throw WebPushException("Push message cannot be decrypted", e)
        } catch (e: IllegalArgumentException) {
            throw WebPushException("Push message cannot be decrypted: ${e.message}", e)
        }
    }

    /**
     * Decrypts a Mastodon push message and parses its notification.
     *
     * @throws WebPushException if the message cannot be decrypted or is not a Mastodon notification.
     */
    public fun decryptNotification(body: ByteArray): PushNotification {
        val payload = decrypt(body).decodeToString()
        return try {
            PushNotification.parse(payload)
        } catch (e: IllegalArgumentException) {
            throw WebPushException("Push message is not a Mastodon notification: ${e.message}", e)
        }
    }

    /** Content encryption key and nonce base (RFC 8291 section 3.4, RFC 8188 section 2.2 and 2.3). */
    private fun contentKeys(
        salt: ByteArray,
        senderKey: ByteArray,
    ): Pair<ByteArray, ByteArray> {
        val agreement = KeyAgreement.getInstance("ECDH")
        agreement.init(keys.privateEcKey)
        agreement.doPhase(senderKey.toP256PublicKey(), true)
        val ecdhSecret = agreement.generateSecret()

        val keyInfo = "WebPush: info\u0000".encodeToByteArray() + keys.publicEcKey.toUncompressedPoint() + senderKey
        val ikm = hkdf(salt = keys.authSecret, ikm = ecdhSecret, info = keyInfo, length = P256_FIELD_SIZE)
        val prk = hmac(salt, ikm)
        val cek = expand(prk, "Content-Encoding: aes128gcm\u0000".encodeToByteArray(), KEY_SIZE)
        val nonce = expand(prk, "Content-Encoding: nonce\u0000".encodeToByteArray(), NONCE_SIZE)
        return cek to nonce
    }

    private fun decryptRecords(
        ciphertext: ByteArray,
        recordSize: Int,
        key: ByteArray,
        nonceBase: ByteArray,
    ): ByteArray {
        val records = ciphertext.asList().chunked(recordSize).map { it.toByteArray() }
        val plaintext = ArrayList<Byte>(ciphertext.size)
        records.forEachIndexed { index, record ->
            if (record.size <= TAG_SIZE) throw WebPushException("Truncated record $index")
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce(nonceBase, index)))
            val padded = cipher.doFinal(record)
            val last = index == records.lastIndex
            plaintext.addAll(unpad(padded, last, index).asList())
        }
        return plaintext.toByteArray()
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

    /** Nonce of a record: the nonce base XOR the record sequence number, big-endian. */
    private fun nonce(
        base: ByteArray,
        index: Int,
    ): ByteArray {
        val nonce = base.copyOf()
        var sequence = index.toLong()
        for (i in nonce.lastIndex downTo nonce.size - Long.SIZE_BYTES) {
            nonce[i] = (nonce[i].toInt() xor (sequence and 0xFF).toInt()).toByte()
            sequence = sequence shr Byte.SIZE_BITS
        }
        return nonce
    }
}

private fun hmac(
    key: ByteArray,
    data: ByteArray,
): ByteArray = Mac.getInstance(HMAC).apply { init(SecretKeySpec(key, HMAC)) }.doFinal(data)

/** HKDF-Expand for a single block of output (at most 32 bytes). */
private fun expand(
    prk: ByteArray,
    info: ByteArray,
    length: Int,
): ByteArray = hmac(prk, info + 1.toByte()).copyOf(length)

private fun hkdf(
    salt: ByteArray,
    ikm: ByteArray,
    info: ByteArray,
    length: Int,
): ByteArray = expand(hmac(salt, ikm), info, length)
