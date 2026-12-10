package org.litote.mastodon.ktor.sdk.read

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class WebPushKeysTest {
    @Test
    fun `GIVEN generated keys WHEN restored from their encoding THEN keeps the same keys`() =
        runTest {
            val keys = WebPushKeys.generate()

            val restored = WebPushKeys.of(keys.privateKey, keys.publicKeys)

            assertEquals(keys.publicKeys, restored.publicKeys)
            assertEquals(keys.privateKey, restored.privateKey)
            assertEquals(
                65,
                keys.publicKeys.p256dh
                    .decodeBase64Url()
                    .size,
            )
            assertEquals(
                16,
                keys.publicKeys.auth
                    .decodeBase64Url()
                    .size,
            )
            assertEquals(32, keys.privateKey.decodeBase64Url().size)
        }

    @Test
    fun `GIVEN keys WHEN toString THEN the private key is not printed`() =
        runTest {
            val keys = WebPushKeys.generate()

            assertFalse(keys.privateKey in keys.toString())
        }

    @Test
    fun `GIVEN invalid keys WHEN of THEN throws IllegalArgumentException`() =
        runTest {
            val keys = WebPushKeys.generate()

            assertFailsWith<IllegalArgumentException> { WebPushKeys.of(keys.privateKey, keys.publicKeys.copy(auth = "AAAA")) }
            assertFailsWith<IllegalArgumentException> { WebPushKeys.of(keys.privateKey, keys.publicKeys.copy(p256dh = "AAAA")) }
            assertFailsWith<IllegalArgumentException> { WebPushKeys.of("AAAA", keys.publicKeys) }
            // a point outside the curve
            val outside = ByteArray(65).also { it[0] = 4 }.encodeBase64Url()
            assertFailsWith<IllegalArgumentException> { WebPushKeys.of(keys.privateKey, keys.publicKeys.copy(p256dh = outside)) }
        }

    @Test
    fun `GIVEN base64 with padding or standard alphabet WHEN decoded THEN same bytes`() {
        val bytes = byteArrayOf(-5, -1, 0x3e, 1)

        assertEquals(bytes.toList(), "+/8+AQ==".decodeBase64Url().toList())
        assertEquals(bytes.toList(), bytes.encodeBase64Url().decodeBase64Url().toList())
    }
}
