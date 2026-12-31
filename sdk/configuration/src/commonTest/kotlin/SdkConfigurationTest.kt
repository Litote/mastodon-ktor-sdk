package org.litote.mastodon.ktor.sdk.configuration

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.api.model.WebPushSubscription
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SdkConfigurationTest {
    @Test
    fun `GIVEN server and token WHEN toClientConfiguration THEN baseUrl uses https`() {
        val config = SdkConfiguration(server = "mastodon.social", token = "mytoken")

        val clientConfig = config.toClientConfiguration()

        assertEquals("https://mastodon.social/", clientConfig.baseUrl)
    }

    @Test
    fun `GIVEN SdkConfiguration defaults WHEN created THEN visibility is unlisted and language is en`() {
        val config = SdkConfiguration(server = "example.com", token = "token")

        assertEquals("unlisted", config.visibility)
        assertEquals("en", config.language)
    }

    @Test
    fun `GIVEN custom visibility and language WHEN SdkConfiguration created THEN values are preserved`() {
        val config = SdkConfiguration(server = "example.com", token = "token", visibility = "public", language = "de")

        assertEquals("public", config.visibility)
        assertEquals("de", config.language)
    }

    @Test
    fun `GIVEN server with subdomain WHEN toClientConfiguration THEN baseUrl preserves subdomain`() {
        val config = SdkConfiguration(server = "fosstodon.org", token = "mytoken")

        val clientConfig = config.toClientConfiguration()

        assertEquals("https://fosstodon.org/", clientConfig.baseUrl)
    }

    @Test
    fun `GIVEN a token WHEN a request is authenticated THEN it is sent as a Bearer token`() {
        val clientConfig = SdkConfiguration(server = "mastodon.social", token = "mytoken").toClientConfiguration()
        val request = HttpRequestBuilder()

        clientConfig.authenticate(request, listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2)))

        assertEquals(listOf("Bearer mytoken"), request.headers.getAll(HttpHeaders.Authorization))
    }

    // CIO has no TLS on Kotlin/Native: the engine of each platform is used instead (Curl, WinHttp, Darwin, OkHttp, Js)
    @Test
    fun `GIVEN SdkConfiguration WHEN toClientConfiguration THEN the client does not use the CIO engine`() {
        val clientConfig = SdkConfiguration(server = "mastodon.social", token = "mytoken").toClientConfiguration()

        clientConfig.client.use { client ->
            assertNotEquals("CIOEngine", client.engine::class.simpleName)
        }
    }

    // Mastodon serializes the id of a Web Push subscription as a JSON number (REST::WebPushSubscriptionSerializer),
    // unlike the ids of the other entities: the OpenAPI spec 5.0.0 types it as an integer
    @Test
    fun `GIVEN a subscription whose id is a JSON number WHEN decoded with the client JSON THEN the id is read as a number`() {
        val json = SdkConfiguration(server = "mastodon.social", token = "mytoken").toClientConfiguration().json
        val body =
            """
            {"id":328183,"endpoint":"https://bot.example.com/push/a","standard":true,"policy":"all",
             "alerts":{"mention":true,"status":false,"reblog":false,"follow":false,"follow_request":false,
             "favourite":false,"poll":false,"update":false,"admin.sign_up":false,"admin.report":false},
             "server_key":"BCk-QqERU0q"}
            """.trimIndent()

        val subscription = json.decodeFromString(WebPushSubscription.serializer(), body)

        assertEquals(328183L, subscription.id)
    }

    // isLenient: a JSON number sent where the spec declares a string must still be read
    @Test
    fun `GIVEN a JSON number for a string property WHEN decoded with the client JSON THEN the value is read as a string`() {
        val json = SdkConfiguration(server = "mastodon.social", token = "mytoken").toClientConfiguration().json
        val body =
            """
            {"id":328183,"endpoint":42,"standard":true,"policy":"all",
             "alerts":{"mention":true,"status":false,"reblog":false,"follow":false,"follow_request":false,
             "favourite":false,"poll":false,"update":false,"admin.sign_up":false,"admin.report":false},
             "server_key":"BCk-QqERU0q"}
            """.trimIndent()

        val subscription = json.decodeFromString(WebPushSubscription.serializer(), body)

        assertEquals("42", subscription.endpoint)
    }
}
