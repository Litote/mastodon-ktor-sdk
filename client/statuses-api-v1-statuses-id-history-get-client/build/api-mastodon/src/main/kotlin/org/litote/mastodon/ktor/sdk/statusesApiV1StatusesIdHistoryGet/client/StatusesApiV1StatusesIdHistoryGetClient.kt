package org.litote.mastodon.ktor.sdk.statusesApiV1StatusesIdHistoryGet.client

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
import org.litote.mastodon.ktor.sdk.model.StatusEdit
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface StatusesApiV1StatusesIdHistoryGetClient {
  /**
   * View edit history of a status
   */
  public suspend fun getStatusHistory(id: String): GetStatusHistoryResponse

  @Serializable
  public sealed class GetStatusHistoryResponse : OperationResponse<List<StatusEdit>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStatusHistoryResponseSuccess(
    override val body: List<StatusEdit>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStatusHistoryResponse(),
      OperationResponseSuccess<List<StatusEdit>> {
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
  public data class GetStatusHistoryResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStatusHistoryResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetStatusHistoryResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStatusHistoryResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetStatusHistoryResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStatusHistoryResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetStatusHistoryResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStatusHistoryResponse(),
      OperationResponseUnknownFailure
}

public fun StatusesApiV1StatusesIdHistoryGetClient(configuration: ClientConfiguration = defaultClientConfiguration): StatusesApiV1StatusesIdHistoryGetClient = DefaultStatusesApiV1StatusesIdHistoryGetClient(configuration)

public class DefaultStatusesApiV1StatusesIdHistoryGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StatusesApiV1StatusesIdHistoryGetClient {
  override suspend fun getStatusHistory(id: String): StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponse {
    try {
      val response = configuration.client.`get`("api/v1/statuses/{id}/history".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseSuccess(response.body<List<StatusEdit>>(), response.headers)
        401, 404, 429, 503 -> StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseFailure401(response.body<Error>(), response.headers)
        410 -> StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseFailure410(response.headers)
        422 -> StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseFailure(response.body<ValidationError>(), response.headers)
        else -> StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StatusesApiV1StatusesIdHistoryGetClient.GetStatusHistoryResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
