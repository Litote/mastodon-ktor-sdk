package org.litote.mastodon.ktor.sdk.push

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.api.model.WebPushSubscription
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import org.litote.mastodon.ktor.sdk.read.ReadResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class PushSdkTest {
    private val subscriptionJson =
        """
        {
          "id": "328183",
          "endpoint": "https://bot.example.com/push/a",
          "standard": true,
          "alerts": {
            "mention": true, "status": false, "reblog": false, "follow": false, "follow_request": false,
            "favourite": false, "poll": false, "update": false, "admin.sign_up": false, "admin.report": false
          },
          "server_key": "BCk-QqERU0q-CfYZjcuB6lnyyOYfJ2AifKqfeGIm7Z-HiTU5T9eTG5GxVA0_OH5mMlI4UkkDTpaZwozy0TzdZ2M="
        }
        """.trimIndent()

    private val jsonConfig =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

    private val requests = mutableListOf<HttpRequestData>()

    private fun sdkWith(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): PushSdk {
        val client =
            HttpClient(
                MockEngine { request ->
                    requests += request
                    handler(request)
                },
            ) {
                install(ContentNegotiation) { json(jsonConfig) }
                defaultRequest { url("https://mastodon.social/") }
            }
        return PushSdk(ClientConfiguration(baseUrl = "https://mastodon.social/", client = client, json = jsonConfig))
    }

    private fun sdkResponding(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): PushSdk = sdkWith { respond(content, status, headersOf(HttpHeaders.ContentType, "application/json")) }

    private fun HttpRequestData.jsonBody(): JsonObject =
        Json.parseToJsonElement((body as OutgoingContent.ByteArrayContent).bytes().decodeToString()).jsonObject

    @Test
    fun `GIVEN keys and alerts WHEN subscribe THEN posts the subscription and returns it`() =
        runTest {
            val keys = PushKeys(p256dh = "BCVx", auth = "BTBZ")

            val result =
                sdkResponding(subscriptionJson).subscribe(
                    endpoint = "https://bot.example.com/push/a",
                    keys = keys,
                    alerts = setOf(NotificationTypeEnum.MENTION, NotificationTypeEnum.QUOTE),
                    policy = PushPolicy.FOLLOWED,
                )

            val subscription = assertIs<WebPushSubscription>(assertIs<ReadResult.Success<*>>(result).value)
            assertEquals("328183", subscription.id)
            val request = requests.single()
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/push/subscription", request.url.encodedPath)
            val body = request.jsonBody()
            val sent = body.getValue("subscription").jsonObject
            assertEquals("https://bot.example.com/push/a", sent.getValue("endpoint").jsonPrimitive.content)
            assertEquals(true, sent.getValue("standard").jsonPrimitive.boolean)
            assertEquals(
                "BCVx",
                sent
                    .getValue("keys")
                    .jsonObject
                    .getValue("p256dh")
                    .jsonPrimitive.content,
            )
            assertEquals(
                "BTBZ",
                sent
                    .getValue("keys")
                    .jsonObject
                    .getValue("auth")
                    .jsonPrimitive.content,
            )
            val data = body.getValue("data").jsonObject
            assertEquals("followed", data.getValue("policy").jsonPrimitive.content)
            val alerts = data.getValue("alerts").jsonObject
            assertEquals(true, alerts.getValue("mention").jsonPrimitive.boolean)
            assertEquals(true, alerts.getValue("quote").jsonPrimitive.boolean)
            assertEquals(false, alerts.getValue("follow").jsonPrimitive.boolean)
        }

    @Test
    fun `GIVEN endpoint that is not HTTPS WHEN subscribe THEN throws IllegalArgumentException`() =
        runTest {
            assertFailsWith<IllegalArgumentException> {
                sdkResponding(subscriptionJson).subscribe("http://bot.example.com", PushKeys("a", "b"), emptySet())
            }
        }

    @Test
    fun `GIVEN subscription WHEN subscription THEN returns it`() =
        runTest {
            val result = sdkResponding(subscriptionJson).subscription()

            assertIs<ReadResult.Success<*>>(result)
            assertEquals(HttpMethod.Get, requests.single().method)
        }

    @Test
    fun `GIVEN alerts WHEN update THEN puts them`() =
        runTest {
            val result = sdkResponding(subscriptionJson).update(setOf(NotificationTypeEnum.MENTION), PushPolicy.NONE)

            assertIs<ReadResult.Success<*>>(result)
            val request = requests.single()
            assertEquals(HttpMethod.Put, request.method)
            val body = request.jsonBody()
            assertEquals("none", body.getValue("policy").jsonPrimitive.content)
            assertEquals(
                true,
                body
                    .getValue("data")
                    .jsonObject
                    .getValue("alerts")
                    .jsonObject
                    .getValue("mention")
                    .jsonPrimitive.boolean,
            )
        }

    @Test
    fun `GIVEN subscription WHEN unsubscribe THEN deletes it`() =
        runTest {
            val result = sdkResponding("{}").unsubscribe()

            assertEquals(ReadResult.Success(Unit), result)
            assertEquals(HttpMethod.Delete, requests.single().method)
        }

    @Test
    fun `GIVEN server errors WHEN calling push operations THEN Failure contains server message or HTTP status`() =
        runTest {
            val cases =
                listOf(
                    Triple(
                        HttpStatusCode.Unauthorized,
                        """{"error": "This action is outside the authorized scopes"}""",
                        "This action is outside the authorized scopes",
                    ),
                    Triple(HttpStatusCode.UnprocessableEntity, """{"error": "Validation failed", "details": {}}""", "Validation failed"),
                    Triple(HttpStatusCode.Gone, "", "HTTP 410"),
                    Triple(HttpStatusCode.InternalServerError, "", "HTTP 500"),
                )
            cases.forEach { (status, body, expected) ->
                val sdk = sdkResponding(body, status)

                assertEquals(
                    ReadResult.Failure("Failed to subscribe to push notifications: $expected"),
                    sdk.subscribe("https://bot.example.com", PushKeys("a", "b"), emptySet()),
                )
                assertEquals(ReadResult.Failure("Failed to read push subscription: $expected"), sdk.subscription())
                assertEquals(ReadResult.Failure("Failed to update push subscription: $expected"), sdk.update(emptySet()))
                assertEquals(ReadResult.Failure("Failed to remove push subscription: $expected"), sdk.unsubscribe())
            }
        }

    @Test
    fun `WHEN PushSdk is built from SdkConfiguration THEN no exception is thrown`() {
        PushSdk(SdkConfiguration(server = "mastodon.social", token = "token"))
    }
}
