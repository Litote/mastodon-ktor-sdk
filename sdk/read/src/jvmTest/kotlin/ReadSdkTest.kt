package org.litote.mastodon.ktor.sdk.read

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.api.model.CredentialAccount
import org.litote.mastodon.ktor.sdk.api.model.Notification
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class ReadSdkTest {
    private val accountJson =
        """
        {
          "id": "1",
          "acct": "test", "indexable": false,
          "username": "test",
          "avatar": "https://example.com/avatar.jpg",
          "avatar_static": "https://example.com/avatar.jpg",
          "bot": false,
          "created_at": "2024-01-01T00:00:00Z",
          "display_name": "Test User",
          "emojis": [],
          "fields": [],
          "followers_count": 0,
          "following_count": 0,
          "group": false,
          "header": "https://example.com/header.jpg",
          "header_static": "https://example.com/header.jpg",
          "locked": false,
          "note": "Test bio",
          "statuses_count": 0,
          "uri": "https://mastodon.social/users/test"
        }
        """.trimIndent()

    private val statusJson =
        """
        {
          "id": "123456",
          "content": "<p>Hello World</p>",
          "created_at": "2024-01-01T00:00:00Z",
          "emojis": [],
          "favourites_count": 0,
          "media_attachments": [],
          "mentions": [],
          "reblogs_count": 0,
          "replies_count": 0,
          "sensitive": false,
          "spoiler_text": "",
          "tags": [],
          "uri": "https://mastodon.social/users/test/statuses/123456",
          "visibility": "public",
          "account": $accountJson
        }
        """.trimIndent()

    private val notificationJson =
        """{"id": "n1", "type": "mention", "group_key": "ungrouped-n1", "created_at": "2024-01-01T00:00:00Z", "account": $accountJson, "status": $statusJson}"""

    private val credentialAccountJson =
        accountJson.trimEnd().removeSuffix("}") +
            """
            ,
              "role": {"id": "-99", "name": "", "color": "", "permissions": "0", "highlighted": false},
              "source": {"fields": [], "follow_requests_count": 0, "indexable": false, "note": "", "privacy": "public", "sensitive": false}
            }
            """.trimIndent()

    private val searchJson =
        """
        {
          "accounts": [$accountJson],
          "statuses": [$statusJson],
          "hashtags": [{"id": "1", "name": "kotlin", "url": "https://mastodon.social/tags/kotlin", "history": []}]
        }
        """.trimIndent()

    private val jsonConfig =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

    private val requests = mutableListOf<HttpRequestData>()

    private fun sdkWith(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): ReadSdk {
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
        return ReadSdk(ClientConfiguration(baseUrl = "https://mastodon.social/", client = client, json = jsonConfig))
    }

    private fun sdkResponding(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): ReadSdk = sdkWith { respond(content, status, headersOf(HttpHeaders.ContentType, "application/json")) }

    @Test
    fun `GIVEN statuses WHEN homeTimeline THEN returns statuses and sends limit`() =
        runTest {
            val result = sdkResponding("[$statusJson]").homeTimeline(limit = 5)

            assertIs<ReadResult.Success<*>>(result)
            val statuses = assertIs<List<*>>(result.value)
            assertEquals(1, statuses.size)
            assertEquals("/api/v1/timelines/home", requests.single().url.encodedPath)
            assertEquals("5", requests.single().url.parameters["limit"])
        }

    @Test
    fun `GIVEN timeline being regenerated WHEN homeTimeline THEN returns Failure`() =
        runTest {
            val result = sdkResponding("", HttpStatusCode.PartialContent).homeTimeline()

            assertEquals(
                ReadResult.Failure("Failed to read home timeline: timeline is being regenerated, try again later"),
                result,
            )
        }

    @Test
    fun `GIVEN notifications WHEN notifications THEN returns notifications and sends limit`() =
        runTest {
            val result = sdkResponding("[$notificationJson]").notifications(limit = 3)

            assertIs<ReadResult.Success<*>>(result)
            assertEquals(1, assertIs<List<*>>(result.value).size)
            assertEquals("/api/v1/notifications", requests.single().url.encodedPath)
            assertEquals("3", requests.single().url.parameters["limit"])
        }

    @Test
    fun `GIVEN filter WHEN notifications THEN sends since_id and types`() =
        runTest {
            val filter =
                NotificationFilter(
                    sinceId = "n0",
                    maxId = "n9",
                    types = setOf(NotificationTypeEnum.MENTION),
                    excludeTypes = setOf(NotificationTypeEnum.FOLLOW_REQUEST),
                )

            val result = sdkResponding("[$notificationJson]").notifications(filter, limit = 40)

            assertIs<ReadResult.Success<*>>(result)
            val parameters = requests.single().url.parameters
            assertEquals("n0", parameters["since_id"])
            assertEquals("n9", parameters["max_id"])
            assertEquals(listOf("mention"), parameters.getAll("types[]") ?: parameters.getAll("types"))
            assertEquals(
                listOf("follow_request"),
                parameters.getAll("exclude_types[]") ?: parameters.getAll("exclude_types"),
            )
            assertEquals("40", parameters["limit"])
        }

    @Test
    fun `GIVEN empty filter WHEN notifications THEN no filter parameter is sent`() =
        runTest {
            sdkResponding("[]").notifications(NotificationFilter())

            val names =
                requests
                    .single()
                    .url.parameters
                    .names()
            assertEquals(setOf("limit", "include_filtered"), names)
        }

    @Test
    fun `GIVEN notification WHEN notification THEN returns it`() =
        runTest {
            val result = sdkResponding(notificationJson).notification("n1")

            val notification = assertIs<ReadResult.Success<*>>(result).value
            assertEquals("n1", assertIs<Notification>(notification).id)
            assertEquals(NotificationTypeEnum.MENTION, notification.type)
            assertEquals("/api/v1/notifications/n1", requests.single().url.encodedPath)
        }

    @Test
    fun `GIVEN blank id WHEN notification THEN throws IllegalArgumentException`() =
        runTest {
            assertFailsWith<IllegalArgumentException> { sdkResponding(notificationJson).notification(" ") }
        }

    @Test
    fun `GIVEN credentials WHEN verifyCredentials THEN returns account`() =
        runTest {
            val result = sdkResponding(credentialAccountJson).verifyCredentials()

            val account = assertIs<ReadResult.Success<*>>(result).value
            assertEquals("test", assertIs<CredentialAccount>(account).acct)
            assertEquals("/api/v1/accounts/verify_credentials", requests.single().url.encodedPath)
        }

    @Test
    fun `GIVEN search results WHEN search with type THEN returns results and sends query parameters`() =
        runTest {
            val result = sdkResponding(searchJson).search("kotlin", SearchType.HASHTAGS, limit = 10)

            assertIs<ReadResult.Success<*>>(result)
            val parameters = requests.single().url.parameters
            assertEquals("/api/v2/search", requests.single().url.encodedPath)
            assertEquals("kotlin", parameters["q"])
            assertEquals("hashtags", parameters["type"])
            assertEquals("10", parameters["limit"])
        }

    @Test
    fun `GIVEN no type WHEN search THEN type parameter is not sent`() =
        runTest {
            sdkResponding(searchJson).search("kotlin")

            assertEquals(null, requests.single().url.parameters["type"])
        }

    @Test
    fun `GIVEN server errors WHEN reading THEN Failure contains server message or HTTP status`() =
        runTest {
            val cases =
                listOf(
                    Triple(
                        HttpStatusCode.Unauthorized,
                        """{"error": "invalid_token", "error_description": "Token revoked"}""",
                        "invalid_token (Token revoked)",
                    ),
                    Triple(HttpStatusCode.Unauthorized, """{"error": "invalid_token"}""", "invalid_token"),
                    Triple(HttpStatusCode.UnprocessableEntity, """{"error": "Validation failed", "details": {}}""", "Validation failed"),
                    Triple(HttpStatusCode.Gone, "", "HTTP 410"),
                    Triple(HttpStatusCode.InternalServerError, "", "HTTP 500"),
                )
            cases.forEach { (status, body, expected) ->
                val sdk = sdkResponding(body, status)

                assertEquals(ReadResult.Failure("Failed to read home timeline: $expected"), sdk.homeTimeline())
                assertEquals(ReadResult.Failure("Failed to read notifications: $expected"), sdk.notifications())
                assertEquals(ReadResult.Failure("Failed to search: $expected"), sdk.search("kotlin"))
                assertEquals(ReadResult.Failure("Failed to read notification n1: $expected"), sdk.notification("n1"))
                assertEquals(ReadResult.Failure("Failed to verify credentials: $expected"), sdk.verifyCredentials())
            }
        }

    @Test
    fun `GIVEN out of range limit WHEN reading THEN throws IllegalArgumentException`() =
        runTest {
            val sdk = sdkResponding("[]")

            assertFailsWith<IllegalArgumentException> { sdk.homeTimeline(limit = 0) }
            assertFailsWith<IllegalArgumentException> { sdk.notifications(limit = 41) }
            assertFailsWith<IllegalArgumentException> { sdk.search("kotlin", limit = 41) }
        }

    @Test
    fun `GIVEN blank query WHEN search THEN throws IllegalArgumentException`() =
        runTest {
            assertFailsWith<IllegalArgumentException> { sdkResponding(searchJson).search("  ") }
        }

    @Test
    fun `WHEN ReadSdk is built from SdkConfiguration THEN no exception is thrown`() {
        ReadSdk(SdkConfiguration(server = "mastodon.social", token = "token"))
    }
}
