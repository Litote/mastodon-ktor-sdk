package org.litote.mastodon.ktor.sdk.streamingApiV1StreamingUserGet.client

import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration

public interface StreamingApiV1StreamingUserGetClient {
  /**
   * Watch your home timeline and notifications
   */
  public suspend fun getStreamingUser(block: suspend ClientSSESession.() -> Unit)
}

public fun StreamingApiV1StreamingUserGetClient(configuration: ClientConfiguration = defaultClientConfiguration): StreamingApiV1StreamingUserGetClient = DefaultStreamingApiV1StreamingUserGetClient(configuration)

public class DefaultStreamingApiV1StreamingUserGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StreamingApiV1StreamingUserGetClient {
  override suspend fun getStreamingUser(block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "api/v1/streaming/user", request = {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      ) {
        block()
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
