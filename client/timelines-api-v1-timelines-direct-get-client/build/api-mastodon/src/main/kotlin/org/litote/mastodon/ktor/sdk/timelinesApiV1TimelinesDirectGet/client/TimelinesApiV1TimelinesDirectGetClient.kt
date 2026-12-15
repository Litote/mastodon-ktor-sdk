package org.litote.mastodon.ktor.sdk.timelinesApiV1TimelinesDirectGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsget3725d373.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetE187bee5.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA67b1111.model.Status

public interface TimelinesApiV1TimelinesDirectGetClient {
  /**
   * View direct timeline
   */
  public suspend fun getTimelineDirect(
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetTimelineDirectResponse

  @Serializable
  public sealed class GetTimelineDirectResponse : OperationResponse<List<Status>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTimelineDirectResponseSuccess(
    override val body: List<Status>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineDirectResponse(),
      OperationResponseSuccess<List<Status>> {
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
  public data class GetTimelineDirectResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineDirectResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTimelineDirectResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineDirectResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTimelineDirectResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineDirectResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTimelineDirectResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineDirectResponse(),
      OperationResponseUnknownFailure
}

public fun TimelinesApiV1TimelinesDirectGetClient(configuration: ClientConfiguration = defaultClientConfiguration): TimelinesApiV1TimelinesDirectGetClient = DefaultTimelinesApiV1TimelinesDirectGetClient(configuration)

public class DefaultTimelinesApiV1TimelinesDirectGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TimelinesApiV1TimelinesDirectGetClient {
  override suspend fun getTimelineDirect(
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponse {
    try {
      val response = configuration.client.`get`("api/v1/timelines/direct") {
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
      }
      return when (response.status.value) {
        200 -> TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseSuccess(response.body<List<Status>>(), response.headers)
        401, 404, 429, 503 -> TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseFailure401(response.body<Error>(), response.headers)
        410 -> TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseFailure410(response.headers)
        422 -> TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TimelinesApiV1TimelinesDirectGetClient.GetTimelineDirectResponseUnknownFailure(500)
    }
  }
}
