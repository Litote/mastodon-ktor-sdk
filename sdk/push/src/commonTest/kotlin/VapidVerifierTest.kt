package org.litote.mastodon.ktor.sdk.push

import dev.whyoleg.cryptography.algorithms.EC
import dev.whyoleg.cryptography.algorithms.ECDSA
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class VapidVerifierTest {
    private val now = Instant.parse("2026-12-10T12:00:00Z")
    private val audience = "https://bot.example.com"

    private suspend fun keyPair(): ECDSA.KeyPair = crypto.get(ECDSA).keyPairGenerator(EC.Curve.P256).generateKey()

    private suspend fun ECDSA.KeyPair.publicKeyBase64Url(): String = publicKey.encodeToByteArray(EC.PublicKey.Format.RAW).encodeBase64Url()

    private suspend fun token(
        keys: ECDSA.KeyPair,
        aud: String = audience,
        exp: Instant = now + 1.hours,
        alg: String = "ES256",
    ): String {
        val header = """{"typ":"JWT","alg":"$alg"}""".encodeToByteArray().encodeBase64Url()
        val claims = """{"aud":"$aud","exp":${exp.epochSeconds},"sub":"mailto:admin@example.com"}""".encodeToByteArray().encodeBase64Url()
        val signature =
            keys.privateKey
                .signatureGenerator(SHA256, ECDSA.SignatureFormat.RAW)
                .generateSignature("$header.$claims".encodeToByteArray())
        return "$header.$claims.${signature.encodeBase64Url()}"
    }

    private class Server(
        val keys: ECDSA.KeyPair,
        val key: String,
    ) {
        val verifier = VapidVerifier(key)

        fun authorization(
            token: String,
            key: String = this.key,
        ) = "vapid t=$token, k=$key"
    }

    private suspend fun server(): Server = keyPair().let { Server(it, it.publicKeyBase64Url()) }

    @Test
    fun `GIVEN token signed by the server WHEN verify THEN returns true`() =
        runTest {
            val server = server()

            assertTrue(server.verifier.verify(server.authorization(token(server.keys)), audience, now))
            assertTrue(server.verifier.verify(server.authorization(token(server.keys)), "$audience/", now))
        }

    @Test
    fun `GIVEN token signed by another key WHEN verify THEN returns false`() =
        runTest {
            val server = server()

            assertFalse(server.verifier.verify(server.authorization(token(keyPair())), audience, now))
        }

    @Test
    fun `GIVEN key that is not the server key WHEN verify THEN returns false`() =
        runTest {
            val server = server()
            val token = token(server.keys)

            assertFalse(server.verifier.verify(server.authorization(token, keyPair().publicKeyBase64Url()), audience, now))
            assertFalse(server.verifier.verify(server.authorization(token, "%%%"), audience, now))
        }

    @Test
    fun `GIVEN invalid claims WHEN verify THEN returns false`() =
        runTest {
            val server = server()

            assertFalse(server.verifier.verify(server.authorization(token(server.keys, aud = "https://other.example.com")), audience, now))
            assertFalse(server.verifier.verify(server.authorization(token(server.keys, exp = now - 1.seconds)), audience, now))
            assertFalse(server.verifier.verify(server.authorization(token(server.keys, exp = now + 25.hours)), audience, now))
            assertFalse(server.verifier.verify(server.authorization(token(server.keys, alg = "none")), audience, now))
        }

    @Test
    fun `GIVEN malformed authorization WHEN verify THEN returns false`() =
        runTest {
            val server = server()
            val verifier = server.verifier

            assertFalse(verifier.verify(null, audience, now))
            assertFalse(verifier.verify("Bearer abc", audience, now))
            assertFalse(verifier.verify("vapid k=${server.key}", audience, now))
            assertFalse(verifier.verify(server.authorization("a.b"), audience, now))
            assertFalse(verifier.verify(server.authorization("%%.%%.%%"), audience, now))
            val tampered = token(server.keys).let { it.dropLast(2) + if (it.endsWith("AA")) "BB" else "AA" }
            assertFalse(verifier.verify(server.authorization(tampered), audience, now))
            val truncated = token(server.keys).dropLast(4)
            assertFalse(verifier.verify(server.authorization(truncated), audience, now))
        }

    @Test
    fun `GIVEN signature that is not 64 bytes long WHEN verify THEN returns false`() =
        runTest {
            val server = server()
            val unsigned = token(server.keys).substringBeforeLast('.')

            listOf(0, 61, 63, 65).forEach { size ->
                val token = "$unsigned.${ByteArray(size).encodeBase64Url()}"
                assertFalse(server.verifier.verify(server.authorization(token), audience, now), "$size bytes")
            }
        }

    @Test
    fun `GIVEN server key outside the curve WHEN verify THEN returns false`() =
        runTest {
            val server = server()
            val outside = ByteArray(65).also { it[0] = 4 }.encodeBase64Url()

            assertFalse(VapidVerifier(outside).verify(server.authorization(token(server.keys), outside), audience, now))
        }

    @Test
    fun `GIVEN server key that is not a P-256 point WHEN created THEN throws IllegalArgumentException`() {
        assertFailsWith<IllegalArgumentException> { VapidVerifier("AAAA") }
    }
}
