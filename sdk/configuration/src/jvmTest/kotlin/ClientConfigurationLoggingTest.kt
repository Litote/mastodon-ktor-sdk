package org.litote.mastodon.ktor.sdk.configuration

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class ClientConfigurationLoggingTest {
    @Test
    fun `GIVEN headers logged WHEN a request is sent with a token THEN the token is masked in the logs`() =
        runTest {
            val token = "secret-token-value"
            val logs = StringBuilder()
            val client =
                HttpClient(MockEngine { respondOk() }) {
                    ClientConfiguration.defaultHttpClientConfig(
                        baseUrl = "https://mastodon.social/",
                        json = Json,
                        logLevel = LogLevel.HEADERS,
                        httpClientAuthorization = { defaultRequest { header(HttpHeaders.Authorization, "Bearer $token") } },
                    )()
                    install(Logging) {
                        logger =
                            object : Logger {
                                override fun log(message: String) {
                                    logs.appendLine(message)
                                }
                            }
                    }
                }

            client.get("api/v1/accounts/verify_credentials")

            assertContains(logs, "Authorization: ***")
            assertFalse(logs.contains(token), "the token must not appear in the logs:\n$logs")
        }
}
