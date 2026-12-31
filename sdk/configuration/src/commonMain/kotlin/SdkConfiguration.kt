package org.litote.mastodon.ktor.sdk.configuration

import kotlinx.serialization.json.Json
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration

/**
 * Configuration required to connect to a Mastodon server and post statuses.
 *
 * @property server Hostname of the Mastodon instance (e.g. `mastodon.social`). Must not include the scheme.
 * @property token OAuth2 bearer token used to authenticate API requests.
 * @property visibility Default visibility for posted statuses. Accepted values: `public`, `unlisted`, `private`, `direct`.
 * @property language BCP 47 language tag applied to posted statuses (e.g. `en`, `fr`).
 * @property simulate When `true`, SDK calls return [org.litote.mastodon.ktor.sdk.send.SendResult.Simulated] without
 *   contacting the Mastodon server.
 */
public data class SdkConfiguration(
    val server: String,
    val token: String,
    val visibility: String = "unlisted",
    val language: String = "en",
    val simulate: Boolean = false,
)

/**
 * Converts this [SdkConfiguration] into a low-level [ClientConfiguration] suitable for the
 * generated Ktor API clients.
 *
 * The resulting configuration:
 * - Sets the base URL to `https://<server>/`
 * - Installs JSON content negotiation with lenient deserialization (unknown keys ignored, input values coerced, and
 *   unquoted values read as strings, should Mastodon send a JSON number where the spec declares a string)
 * - Adds an `Authorization: Bearer <token>` header to the requests of the generated clients (`OAuth2` scheme of the spec);
 *   a request sent directly with [ClientConfiguration.client] carries no token
 * - Enables Ktor logging
 */
public fun SdkConfiguration.toClientConfiguration(): ClientConfiguration {
    val json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
        }
    return ClientConfiguration(
        baseUrl = "https://$server/",
        json = json,
        oauth2 = token,
    )
}
