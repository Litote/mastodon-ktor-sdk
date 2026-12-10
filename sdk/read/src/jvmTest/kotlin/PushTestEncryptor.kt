package org.litote.mastodon.ktor.sdk.read

import java.nio.ByteBuffer
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.interfaces.ECPublicKey
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Sender side of RFC 8291, as an application server such as Mastodon: encrypts a message for [receiver]. */
internal fun encryptPushMessage(
    receiver: PushKeys,
    plaintext: ByteArray,
    recordSize: Int = 4096,
): ByteArray {
    val generator = KeyPairGenerator.getInstance("EC").apply { initialize(p256) }
    val sender = generator.generateKeyPair()
    val senderPublic = (sender.public as ECPublicKey).toUncompressedPoint()
    val receiverPublic = receiver.p256dh.decodeBase64Url()
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }

    val agreement = KeyAgreement.getInstance("ECDH")
    agreement.init(sender.private)
    agreement.doPhase(receiverPublic.toP256PublicKey(), true)
    val ecdh = agreement.generateSecret()
    val keyInfo = "WebPush: info\u0000".encodeToByteArray() + receiverPublic + senderPublic
    val ikm = hmac(hmac(receiver.auth.decodeBase64Url(), ecdh), keyInfo + 1.toByte())
    val prk = hmac(salt, ikm)
    val cek = hmac(prk, "Content-Encoding: aes128gcm\u0000".encodeToByteArray() + 1.toByte()).copyOf(16)
    val nonceBase = hmac(prk, "Content-Encoding: nonce\u0000".encodeToByteArray() + 1.toByte()).copyOf(12)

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
            val nonce = nonceBase.copyOf()
            nonce[nonce.lastIndex] = (nonce[nonce.lastIndex].toInt() xor index).toByte()
            Cipher.getInstance("AES/GCM/NoPadding").run {
                init(Cipher.ENCRYPT_MODE, SecretKeySpec(cek, "AES"), GCMParameterSpec(128, nonce))
                doFinal(chunk + delimiter)
            }
        }
    val header =
        ByteBuffer
            .allocate(16 + 4 + 1 + senderPublic.size)
            .put(salt)
            .putInt(recordSize)
            .put(senderPublic.size.toByte())
            .put(senderPublic)
            .array()
    return records.fold(header) { body, record -> body + record }
}

private fun hmac(
    key: ByteArray,
    data: ByteArray,
): ByteArray = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(key, "HmacSHA256")) }.doFinal(data)
