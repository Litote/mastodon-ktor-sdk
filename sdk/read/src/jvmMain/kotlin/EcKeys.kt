package org.litote.mastodon.ktor.sdk.read

import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.KeyFactory
import java.security.interfaces.ECPrivateKey
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPrivateKeySpec
import java.security.spec.ECPublicKeySpec
import java.util.Base64

/** Size of a P-256 coordinate or private scalar, in bytes. */
internal const val P256_FIELD_SIZE = 32

/** Size of an uncompressed P-256 point: `0x04 || x || y`. */
internal const val P256_POINT_SIZE = 1 + 2 * P256_FIELD_SIZE

private const val UNCOMPRESSED_POINT = 0x04.toByte()

internal val p256: ECParameterSpec =
    AlgorithmParameters
        .getInstance("EC")
        .apply { init(ECGenParameterSpec("secp256r1")) }
        .getParameterSpec(ECParameterSpec::class.java)

/** Decodes base64url, with or without padding, and also accepts the standard alphabet. */
internal fun String.decodeBase64Url(): ByteArray = Base64.getUrlDecoder().decode(trim().replace('+', '-').replace('/', '_').trimEnd('='))

internal fun ByteArray.encodeBase64Url(): String = Base64.getUrlEncoder().withoutPadding().encodeToString(this)

/** Decodes an uncompressed P-256 point. */
internal fun ByteArray.toP256PublicKey(): ECPublicKey {
    require(size == P256_POINT_SIZE && this[0] == UNCOMPRESSED_POINT) { "Not an uncompressed P-256 public key" }
    val point =
        ECPoint(
            BigInteger(1, copyOfRange(1, 1 + P256_FIELD_SIZE)),
            BigInteger(1, copyOfRange(1 + P256_FIELD_SIZE, P256_POINT_SIZE)),
        )
    return KeyFactory.getInstance("EC").generatePublic(ECPublicKeySpec(point, p256)) as ECPublicKey
}

/** Decodes a raw P-256 private scalar. */
internal fun ByteArray.toP256PrivateKey(): ECPrivateKey {
    require(size == P256_FIELD_SIZE) { "Not a P-256 private key" }
    return KeyFactory.getInstance("EC").generatePrivate(ECPrivateKeySpec(BigInteger(1, this), p256)) as ECPrivateKey
}

/** Encodes as an uncompressed point. */
internal fun ECPublicKey.toUncompressedPoint(): ByteArray =
    byteArrayOf(UNCOMPRESSED_POINT) + w.affineX.toFixedSize() + w.affineY.toFixedSize()

/** Encodes the private scalar on 32 bytes. */
internal fun ECPrivateKey.toRawScalar(): ByteArray = s.toFixedSize()

private fun BigInteger.toFixedSize(): ByteArray {
    val bytes = toByteArray()
    return when {
        bytes.size == P256_FIELD_SIZE -> bytes

        // sign byte of a positive number with the high bit set
        bytes.size > P256_FIELD_SIZE -> bytes.copyOfRange(bytes.size - P256_FIELD_SIZE, bytes.size)

        else -> ByteArray(P256_FIELD_SIZE - bytes.size) + bytes
    }
}
