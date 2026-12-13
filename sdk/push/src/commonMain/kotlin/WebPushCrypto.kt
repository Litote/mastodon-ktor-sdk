package org.litote.mastodon.ktor.sdk.push

import dev.whyoleg.cryptography.BinarySize.Companion.bytes
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDH
import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.HKDF
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlinx.coroutines.CancellationException
import kotlin.io.encoding.Base64

/** Size of a P-256 coordinate or private scalar, in bytes. */
internal const val P256_FIELD_SIZE = 32

/** Size of an uncompressed P-256 point: `0x04 || x || y`. */
internal const val P256_POINT_SIZE = 1 + 2 * P256_FIELD_SIZE

private const val UNCOMPRESSED_POINT = 0x04.toByte()

private const val PUBLIC_KEY = "public key"

/** The best provider of each target: JDK, WebCrypto, OpenSSL3, or CryptoKit and CommonCrypto on Apple targets. */
internal val crypto: CryptographyProvider get() = CryptographyProvider.Default

private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

/** Decodes base64url, with or without padding, and also accepts the standard alphabet. */
internal fun String.decodeBase64Url(): ByteArray = base64Url.decode(trim().replace('+', '-').replace('/', '_'))

internal fun ByteArray.encodeBase64Url(): String = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT).encode(this)

/** Checks the size and prefix of an uncompressed P-256 point, without checking that it is on the curve. */
internal fun ByteArray.requireUncompressedP256Point(): ByteArray {
    require(size == P256_POINT_SIZE && this[0] == UNCOMPRESSED_POINT) { "Not an uncompressed P-256 public key" }
    return this
}

/** Decodes an uncompressed P-256 point as an ECDH public key. */
internal suspend fun ByteArray.toEcdhPublicKey(): ECDH.PublicKey =
    decodingKey(PUBLIC_KEY) {
        crypto.get(ECDH).publicKeyDecoder(EC.Curve.P256).decodeFromByteArray(EC.PublicKey.Format.RAW, requireUncompressedP256Point())
    }

/** Decodes an uncompressed P-256 point as an ECDSA public key. */
internal suspend fun ByteArray.toEcdsaPublicKey(): ECDSA.PublicKey =
    decodingKey(PUBLIC_KEY) {
        crypto.get(ECDSA).publicKeyDecoder(EC.Curve.P256).decodeFromByteArray(EC.PublicKey.Format.RAW, requireUncompressedP256Point())
    }

/** Decodes a raw P-256 private scalar as an ECDH private key. */
internal suspend fun ByteArray.toEcdhPrivateKey(): ECDH.PrivateKey {
    require(size == P256_FIELD_SIZE) { "Not a P-256 private key" }
    return decodingKey("private key") {
        crypto.get(ECDH).privateKeyDecoder(EC.Curve.P256).decodeFromByteArray(EC.PrivateKey.Format.RAW, this)
    }
}

/** HKDF-SHA256 (RFC 5869). */
internal suspend fun hkdf(
    salt: ByteArray,
    ikm: ByteArray,
    info: ByteArray,
    length: Int,
): ByteArray =
    crypto
        .get(HKDF)
        .secretDerivation(digest = SHA256, outputSize = length.bytes, salt = salt, info = info)
        .deriveSecretToByteArray(ikm)

/**
 * Runs [block], and returns the error of the provider it throws (a point outside the curve, a wrong authentication tag…).
 *
 * The providers report them with their own exceptions; the WebCrypto ones are not even an [Exception] on JS and Wasm.
 * A cancellation or an [Error] is thrown again.
 */
internal suspend fun <T> catchingCryptoError(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Error) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }

/** Runs [block], reporting any error of the provider as an [IllegalArgumentException]. */
private suspend fun <T> decodingKey(
    name: String,
    block: suspend () -> T,
): T =
    catchingCryptoError(block).getOrElse { e ->
        throw e as? IllegalArgumentException ?: IllegalArgumentException("Not a valid P-256 $name", e)
    }

/** Checks that [publicKey] is a point of the curve: the JDK decodes any point, but its key agreement checks it. */
internal suspend fun ECDH.PrivateKey.requireValidPublicKey(publicKey: ECDH.PublicKey) {
    decodingKey(PUBLIC_KEY) { sharedSecretGenerator().generateSharedSecretToByteArray(publicKey) }
}
