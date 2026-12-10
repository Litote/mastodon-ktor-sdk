package org.litote.mastodon.ktor.sdk.read

import kotlinx.coroutines.test.runTest
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WebPushDecryptorTest {
    // RFC 8291, section 5 and appendix A
    private suspend fun rfcKeys() =
        WebPushKeys.of(
            privateKey = "q1dXpw3UpT5VOmu_cf_v6ih07Aems3njxI-JWgLcM94",
            publicKeys =
                PushKeys(
                    p256dh = "BCVxsr7N_eNgVRqvHtD0zTZsEc6-VV-JvLexhqUzORcxaOzi6-AYWXvTBHm4bjyPjs7Vd8pZGH6SRpkNtoIAiw4",
                    auth = "BTBZMqHH6r4Tts7J_aSIgg",
                ),
        )

    private val rfcMessage =
        (
            "DGv6ra1nlYgDCS1FRnbzlwAAEABBBP4z9KsN6nGRTbVYI_c7VJSPQTBtkgcy27ml" +
                "mlMoZIIgDll6e3vCYLocInmYWAmS6TlzAC8wEqKK6PBru3jl7A_yl95bQpu6cVPT" +
                "pK4Mqgkf1CXztLVBSt2Ks3oZwbuwXPXLWyouBWLVWGNWQexSgSxsj_Qulcy4a-fN"
        ).decodeBase64Url()

    @Test
    fun `GIVEN RFC 8291 example WHEN decrypt THEN returns its plaintext`() =
        runTest {
            val plaintext = WebPushDecryptor(rfcKeys()).decrypt(rfcMessage)

            assertEquals("When I grow up, I want to be a watermelon", plaintext.decodeToString())
        }

    @Test
    fun `GIVEN tampered message WHEN decrypt THEN throws WebPushException`() =
        runTest {
            val tampered = rfcMessage.copyOf().also { it[it.lastIndex] = (it[it.lastIndex] + 1).toByte() }

            assertFailsWith<WebPushException> { WebPushDecryptor(rfcKeys()).decrypt(tampered) }
        }

    @Test
    fun `GIVEN other keys WHEN decrypt THEN throws WebPushException`() =
        runTest {
            val keys = WebPushKeys.generate()

            assertFailsWith<WebPushException> { WebPushDecryptor(keys).decrypt(rfcMessage) }
        }

    @Test
    fun `GIVEN malformed messages WHEN decrypt THEN throws WebPushException`() =
        runTest {
            val decryptor = WebPushDecryptor(rfcKeys())

            assertFailsWith<WebPushException> { decryptor.decrypt(ByteArray(10)) }
            // record size too small
            assertFailsWith<WebPushException> {
                decryptor.decrypt(
                    rfcMessage.copyOf().also {
                        it[16] = 0
                        it[17] = 0
                        it[18] = 0
                        it[19] = 5
                    },
                )
            }
            // key id that is not a P-256 point
            assertFailsWith<WebPushException> { decryptor.decrypt(rfcMessage.copyOf().also { it[20] = 3 }) }
            // header only
            assertFailsWith<WebPushException> { decryptor.decrypt(rfcMessage.copyOf(86)) }
        }

    @Test
    fun `GIVEN message of several records WHEN decrypt THEN returns the whole plaintext`() =
        runTest {
            val keys = WebPushKeys.generate()
            val plaintext = "A message longer than one record, split by a small record size.".repeat(3)

            val body = encryptPushMessage(keys.publicKeys, plaintext.encodeToByteArray(), recordSize = 40)

            assertEquals(plaintext, WebPushDecryptor(keys).decrypt(body).decodeToString())
        }

    @Test
    fun `GIVEN largest record size WHEN decrypt THEN returns the plaintext of its single record`() =
        runTest {
            val keys = WebPushKeys.generate()

            val body = encryptPushMessage(keys.publicKeys, "hello".encodeToByteArray(), recordSize = Int.MAX_VALUE)

            assertEquals("hello", WebPushDecryptor(keys).decrypt(body).decodeToString())
        }

    @Test
    fun `GIVEN Mastodon push message WHEN decryptNotification THEN returns the notification`() =
        runTest {
            val keys = WebPushKeys.generate()
            val payload =
                """
                {"access_token":"secret","preferred_locale":"fr","notification_id":109876,"notification_type":"mention",
                 "icon":"https://example.com/a.png","title":"Alice vous a mentionné","body":"@bot départs Gare de Lyon"}
                """.trimIndent()

            val notification =
                WebPushDecryptor(keys).decryptNotification(encryptPushMessage(keys.publicKeys, payload.encodeToByteArray()))

            assertEquals(
                PushNotification("109876", NotificationTypeEnum.MENTION, "fr", "Alice vous a mentionné", "@bot départs Gare de Lyon"),
                notification,
            )
        }

    @Test
    fun `GIVEN push message that is not a notification WHEN decryptNotification THEN throws WebPushException`() =
        runTest {
            val keys = WebPushKeys.generate()

            assertFailsWith<WebPushException> {
                WebPushDecryptor(keys).decryptNotification(encryptPushMessage(keys.publicKeys, "hello".encodeToByteArray()))
            }
        }
}
