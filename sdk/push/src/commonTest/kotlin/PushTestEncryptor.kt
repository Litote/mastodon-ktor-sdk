package org.litote.mastodon.ktor.sdk.push

import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDH
import dev.whyoleg.cryptography.random.CryptographyRandom

/** Sender side of RFC 8291, as an application server such as Mastodon: encrypts a message for [receiver]. */
@OptIn(DelicateCryptographyApi::class)
internal suspend fun encryptPushMessage(
    receiver: PushKeys,
    plaintext: ByteArray,
    recordSize: Int = 4096,
): ByteArray {
    val sender = crypto.get(ECDH).keyPairGenerator(EC.Curve.P256).generateKey()
    val senderPublic = sender.publicKey.encodeToByteArray(EC.PublicKey.Format.RAW)
    val receiverPublic = receiver.p256dh.decodeBase64Url()
    val salt = CryptographyRandom.nextBytes(16)

    val ecdh = sender.privateKey.sharedSecretGenerator().generateSharedSecretToByteArray(receiverPublic.toEcdhPublicKey())
    val keyInfo = "WebPush: info\u0000".encodeToByteArray() + receiverPublic + senderPublic
    val ikm = hkdf(receiver.auth.decodeBase64Url(), ecdh, keyInfo, 32)
    val cek = hkdf(salt, ikm, "Content-Encoding: aes128gcm\u0000".encodeToByteArray(), 16)
    val nonceBase = hkdf(salt, ikm, "Content-Encoding: nonce\u0000".encodeToByteArray(), 12)
    val cipher =
        crypto
            .get(AES.GCM)
            .keyDecoder()
            .decodeFromByteArray(AES.Key.Format.RAW, cek)
            .cipher()

    val chunkSize = recordSize - 16 - 1
    val chunks =
        plaintext
            .asList()
            .chunked(chunkSize)
            .map { it.toByteArray() }
            .ifEmpty { listOf(ByteArray(0)) }
    val records =
        chunks.mapIndexed { index, chunk ->
            val delimiter: Byte = if (index == chunks.lastIndex) 2 else 1
            cipher.encryptWithIv(recordNonce(nonceBase, index), chunk + delimiter)
        }
    val recordSizeBytes = ByteArray(4) { (recordSize shr (8 * (3 - it))).toByte() }
    val header = salt + recordSizeBytes + senderPublic.size.toByte() + senderPublic
    return records.fold(header) { body, record -> body + record }
}
