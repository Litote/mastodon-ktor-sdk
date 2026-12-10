package org.litote.mastodon.ktor.sdk.read

import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VapidVerifierTest {
    private val now = Instant.parse("2026-12-10T12:00:00Z")
    private val audience = "https://bot.example.com"
    private val server = keyPair()
    private val serverKey = (server.public as ECPublicKey).toUncompressedPoint().encodeBase64Url()
    private val verifier = VapidVerifier(serverKey)

    private fun keyPair(): KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(p256) }.generateKeyPair()

    private fun token(
        keys: KeyPair = server,
        aud: String = audience,
        exp: Instant = now.plusSeconds(3600),
        alg: String = "ES256",
    ): String {
        val header = """{"typ":"JWT","alg":"$alg"}""".encodeToByteArray().encodeBase64Url()
        val claims = """{"aud":"$aud","exp":${exp.epochSecond},"sub":"mailto:admin@example.com"}""".encodeToByteArray().encodeBase64Url()
        val signature =
            Signature.getInstance("SHA256withECDSAinP1363Format").run {
                initSign(keys.private)
                update("$header.$claims".encodeToByteArray())
                sign()
            }
        return "$header.$claims.${signature.encodeBase64Url()}"
    }

    private fun authorization(
        token: String = token(),
        key: String = serverKey,
    ) = "vapid t=$token, k=$key"

    @Test
    fun `GIVEN token signed by the server WHEN verify THEN returns true`() {
        assertTrue(verifier.verify(authorization(), audience, now))
        assertTrue(verifier.verify(authorization(), "$audience/", now))
    }

    @Test
    fun `GIVEN token signed by another key WHEN verify THEN returns false`() {
        assertFalse(verifier.verify(authorization(token(keys = keyPair())), audience, now))
    }

    @Test
    fun `GIVEN key that is not the server key WHEN verify THEN returns false`() {
        val other = (keyPair().public as ECPublicKey).toUncompressedPoint().encodeBase64Url()

        assertFalse(verifier.verify(authorization(key = other), audience, now))
        assertFalse(verifier.verify(authorization(key = "%%%"), audience, now))
    }

    @Test
    fun `GIVEN invalid claims WHEN verify THEN returns false`() {
        assertFalse(verifier.verify(authorization(token(aud = "https://other.example.com")), audience, now))
        assertFalse(verifier.verify(authorization(token(exp = now.minusSeconds(1))), audience, now))
        assertFalse(verifier.verify(authorization(token(exp = now.plusSeconds(25 * 3600))), audience, now))
        assertFalse(verifier.verify(authorization(token(alg = "none")), audience, now))
    }

    @Test
    fun `GIVEN malformed authorization WHEN verify THEN returns false`() {
        assertFalse(verifier.verify(null, audience, now))
        assertFalse(verifier.verify("Bearer abc", audience, now))
        assertFalse(verifier.verify("vapid k=$serverKey", audience, now))
        assertFalse(verifier.verify(authorization("a.b"), audience, now))
        assertFalse(verifier.verify(authorization("%%.%%.%%"), audience, now))
        val tampered = token().let { it.dropLast(2) + if (it.endsWith("AA")) "BB" else "AA" }
        assertFalse(verifier.verify(authorization(tampered), audience, now))
    }
}
