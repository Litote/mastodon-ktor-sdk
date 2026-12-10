package org.litote.mastodon.ktor.sdk.read

import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDH
import dev.whyoleg.cryptography.random.CryptographyRandom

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
    internal val privateEcKey: ECDH.PrivateKey,
    private val rawPrivateKey: ByteArray,
    internal val publicPoint: ByteArray,
    internal val authSecret: ByteArray,
) {
    public val publicKeys: PushKeys =
        PushKeys(p256dh = publicPoint.encodeBase64Url(), auth = authSecret.encodeBase64Url())

    /** Private key, as the base64url-encoded raw P-256 scalar. Secret: never log it. */
    public val privateKey: String
        get() = rawPrivateKey.encodeBase64Url()

    /** Does not print the private key. */
    override fun toString(): String = "WebPushKeys(p256dh=${publicKeys.p256dh})"

    public companion object {
        /** Generates a new key pair and authentication secret. */
        public suspend fun generate(): WebPushKeys {
            val pair = crypto.get(ECDH).keyPairGenerator(EC.Curve.P256).generateKey()
            return WebPushKeys(
                privateEcKey = pair.privateKey,
                rawPrivateKey = pair.privateKey.encodeToByteArray(EC.PrivateKey.Format.RAW),
                publicPoint = pair.publicKey.encodeToByteArray(EC.PublicKey.Format.RAW),
                authSecret = CryptographyRandom.nextBytes(AUTH_SECRET_SIZE),
            )
        }

        /**
         * Restores keys saved from [privateKey] and [publicKeys].
         *
         * @throws IllegalArgumentException if a key is not valid.
         */
        public suspend fun of(
            privateKey: String,
            publicKeys: PushKeys,
        ): WebPushKeys {
            val auth = publicKeys.auth.decodeBase64Url()
            require(auth.size == AUTH_SECRET_SIZE) { "The authentication secret must have $AUTH_SECRET_SIZE bytes" }
            val publicPoint = publicKeys.p256dh.decodeBase64Url()
            val publicEcKey = publicPoint.toEcdhPublicKey()
            val rawPrivateKey = privateKey.decodeBase64Url()
            val privateEcKey = rawPrivateKey.toEcdhPrivateKey()
            privateEcKey.requireValidPublicKey(publicEcKey)
            return WebPushKeys(privateEcKey, rawPrivateKey, publicPoint, auth)
        }
    }
}
