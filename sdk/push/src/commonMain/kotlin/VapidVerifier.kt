package org.litote.mastodon.ktor.sdk.push

import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private const val JWT_PARTS = 3

/** Size of a raw ES256 signature: `r || s`. */
private const val ES256_SIGNATURE_SIZE = 2 * P256_FIELD_SIZE

/** Longest validity RFC 8292 allows for a VAPID token. */
private val MAX_VALIDITY = 24.hours

/**
 * Checks that a Web Push request comes from the Mastodon server of a subscription (VAPID, RFC 8292).
 *
 * Mastodon signs each push request with its VAPID key, sent as `Authorization: vapid t=<JWT>, k=<public key>`.
 * The public key is the `server_key` of the subscription returned by [PushSdk.subscribe] or [PushSdk.subscription].
 *
 * The encryption already proves that the sender knows the authentication secret of the subscription; this check
 * rejects requests before decrypting them, e.g. from an endpoint URL that leaked.
 *
 * @param serverKey VAPID public key of the server, base64url-encoded (`WebPushSubscription.serverKey`).
 * @throws IllegalArgumentException if [serverKey] is not an uncompressed P-256 public key.
 */
public class VapidVerifier(
    serverKey: String,
) {
    private val serverKeyBytes = serverKey.decodeBase64Url().requireUncompressedP256Point()

    /**
     * Returns `true` if [authorization] is a valid VAPID authorization of the server for [audience].
     *
     * @param authorization Value of the `Authorization` header of the push request.
     * @param audience Origin of the push endpoint, e.g. `https://bot.example.com`.
     * @param now Current time, to check the expiry of the token.
     */
    public suspend fun verify(
        authorization: String?,
        audience: String,
        now: Instant = Clock.System.now(),
    ): Boolean {
        val parameters = authorization?.vapidParameters() ?: return false
        val token = parameters["t"] ?: return false
        val key = parameters["k"]?.let { runCatching { it.decodeBase64Url() }.getOrNull() } ?: return false
        if (!key.contentEquals(serverKeyBytes)) return false
        val parts = token.split('.')
        return parts.size == JWT_PARTS &&
            parts[0].claims()?.string("alg") == "ES256" &&
            parts[1].claims()?.let { it.string("aud") == audience.trimEnd('/') && it.notExpired(now) } == true &&
            signatureIsValid(parts)
    }

    // false for a key outside the curve, a signature that is not base64url or not 64 bytes long
    private suspend fun signatureIsValid(parts: List<String>): Boolean =
        catchingCryptoError {
            val signature = parts[2].decodeBase64Url()
            // checked here: the CryptoKit provider crashes the process on another size, instead of throwing
            require(signature.size == ES256_SIGNATURE_SIZE) { "Not an ES256 signature" }
            serverKeyBytes
                .toEcdsaPublicKey()
                .signatureVerifier(SHA256, ECDSA.SignatureFormat.RAW)
                .tryVerifySignature("${parts[0]}.${parts[1]}".encodeToByteArray(), signature)
        }.getOrDefault(false)
}

/** Parameters of `vapid t=…, k=…`, or `null` if it is another scheme. */
private fun String.vapidParameters(): Map<String, String>? {
    val value = trim()
    if (!value.startsWith("vapid ", ignoreCase = true)) return null
    return value
        .substring("vapid ".length)
        .split(',')
        .mapNotNull { parameter ->
            val separator = parameter.indexOf('=')
            if (separator < 0) null else parameter.substring(0, separator).trim() to parameter.substring(separator + 1).trim()
        }.toMap()
}

private fun String.claims(): JsonObject? =
    try {
        Json.parseToJsonElement(decodeBase64Url().decodeToString()) as? JsonObject
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

private fun JsonObject.string(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull

private fun JsonObject.notExpired(now: Instant): Boolean {
    val expiry = (this["exp"] as? JsonPrimitive)?.longOrNull?.let { Instant.fromEpochSeconds(it) } ?: return false
    return expiry > now && expiry <= now + MAX_VALIDITY
}
