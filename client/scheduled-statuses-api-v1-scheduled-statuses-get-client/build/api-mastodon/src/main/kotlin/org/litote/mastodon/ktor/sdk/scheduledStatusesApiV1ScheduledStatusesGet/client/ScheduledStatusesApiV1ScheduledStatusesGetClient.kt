package org.litote.mastodon.ktor.sdk.scheduledStatusesApiV1ScheduledStatusesGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.Long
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model.ScheduledStatus

public interface ScheduledStatusesApiV1ScheduledStatusesGetClient {
  /**
   * View scheduled statuses
   */
  public suspend fun getScheduledStatuses(
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetScheduledStatusesResponse

  @Serializable
  public sealed class GetScheduledStatusesResponse : OperationResponse<List<ScheduledStatus>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetScheduledStatusesResponseSuccess(
    override val body: List<ScheduledStatus>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScheduledStatusesResponse(),
      OperationResponseSuccess<List<ScheduledStatus>> {
    /**
     * Pagination links for browsing older or newer results. Format: Link: <https://mastodon.example/api/v1/endpoint?max_id=7163058>; rel="next", <https://mastodon.example/api/v1/endpoint?min_id=7275607>; rel="prev". See [RFC 8288](https://www.rfc-editor.org/rfc/rfc8288) for more information.
     */
    public val link: String?
      get() = headers["Link"]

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
  public data class GetScheduledStatusesResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScheduledStatusesResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetScheduledStatusesResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScheduledStatusesResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetScheduledStatusesResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScheduledStatusesResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetScheduledStatusesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScheduledStatusesResponse(),
      OperationResponseUnknownFailure
}

public fun ScheduledStatusesApiV1ScheduledStatusesGetClient(configuration: ClientConfiguration = defaultClientConfiguration): ScheduledStatusesApiV1ScheduledStatusesGetClient = DefaultScheduledStatusesApiV1ScheduledStatusesGetClient(configuration)

public class DefaultScheduledStatusesApiV1ScheduledStatusesGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ScheduledStatusesApiV1ScheduledStatusesGetClient {
  override suspend fun getScheduledStatuses(
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponse {
    try {
      val response = configuration.client.`get`("api/v1/scheduled_statuses") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (minId != null) {
            parameters.append("min_id", minId)
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseSuccess(response.body<List<ScheduledStatus>>(), response.headers)
        401, 404, 429, 503 -> ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseFailure401(response.body<Error>(), response.headers)
        410 -> ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseFailure410(response.headers)
        422 -> ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ScheduledStatusesApiV1ScheduledStatusesGetClient.GetScheduledStatusesResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
