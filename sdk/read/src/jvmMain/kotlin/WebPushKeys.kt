package org.litote.mastodon.ktor.sdk.read

import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.interfaces.ECPrivateKey
import java.security.interfaces.ECPublicKey

private const val AUTH_SECRET_SIZE = 16

/**
 * Keys of a Web Push subscription: an ECDH key pair on the P-256 curve and an authentication secret.
 *
 * The server encrypts each push message for [publicKeys]; [WebPushDecryptor] decrypts it with the private key.
 * They are generated once with [generate], given to [PushSdk.subscribe], and must be kept, e.g. in a secret store,
 * as long as the subscription is used: store [privateKey] and [publicKeys], and restore them with [of].
 *
 * @property publicKeys Public key and authentication secret, base64url-encoded, to give to [PushSdk.subscribe].
 */
public class WebPushKeys private constructor(
    internal val privateEcKey: ECPrivateKey,
    internal val publicEcKey: ECPublicKey,
    internal val authSecret: ByteArray,
) {
    public val publicKeys: PushKeys =
        PushKeys(p256dh = publicEcKey.toUncompressedPoint().encodeBase64Url(), auth = authSecret.encodeBase64Url())

    /** Private key, as the base64url-encoded raw P-256 scalar. Secret: never log it. */
    public val privateKey: String
        get() = privateEcKey.toRawScalar().encodeBase64Url()

    /** Does not print the private key. */
    override fun toString(): String = "WebPushKeys(p256dh=${publicKeys.p256dh})"

    public companion object {
        /** Generates a new key pair and authentication secret. */
        public fun generate(random: SecureRandom = SecureRandom()): WebPushKeys {
            val generator = KeyPairGenerator.getInstance("EC")
            generator.initialize(p256, random)
            val pair = generator.generateKeyPair()
            val auth = ByteArray(AUTH_SECRET_SIZE).also { random.nextBytes(it) }
            return WebPushKeys(pair.private as ECPrivateKey, pair.public as ECPublicKey, auth)
        }

        /**
         * Restores keys saved from [privateKey] and [publicKeys].
         *
         * @throws IllegalArgumentException if a key is not valid.
         */
        public fun of(
            privateKey: String,
            publicKeys: PushKeys,
        ): WebPushKeys {
            val auth = publicKeys.auth.decodeBase64Url()
            require(auth.size == AUTH_SECRET_SIZE) { "The authentication secret must have $AUTH_SECRET_SIZE bytes" }
            return WebPushKeys(
                privateKey.decodeBase64Url().toP256PrivateKey(),
                publicKeys.p256dh.decodeBase64Url().toP256PublicKey(),
                auth,
            )
        }
    }
}
