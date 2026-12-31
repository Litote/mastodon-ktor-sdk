package org.litote.mastodon.ktor.sdk.asyncRefreshesApiV1AlphaAsyncRefreshesIdGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.model.AsyncRefreshResponse
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient {
  /**
   * Get Status of Async Refresh
   */
  public suspend fun getAsyncRefreshV1Alpha(id: String): GetAsyncRefreshV1AlphaResponse

  @Serializable
  public sealed class GetAsyncRefreshV1AlphaResponse : OperationResponse<AsyncRefreshResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseSuccess(
    override val body: AsyncRefreshResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseSuccess<AsyncRefreshResponse> {
    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseUnknownFailure
}

public fun AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient = DefaultAsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient(configuration)

public class DefaultAsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient {
  override suspend fun getAsyncRefreshV1Alpha(id: String): AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponse {
    try {
      val response = configuration.client.`get`("api/v1_alpha/async_refreshes/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseSuccess(response.body<AsyncRefreshResponse>(), response.headers)
        401, 404, 429, 503 -> AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseFailure401(response.body<Error>(), response.headers)
        410 -> AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseFailure410(response.headers)
        422 -> AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AsyncRefreshesApiV1AlphaAsyncRefreshesIdGetClient.GetAsyncRefreshV1AlphaResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
