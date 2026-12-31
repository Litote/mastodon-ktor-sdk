package org.litote.mastodon.ktor.sdk.timelinesApiV1TimelinesHomeGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Any
import kotlin.Boolean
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model.Status

public interface TimelinesApiV1TimelinesHomeGetClient {
  /**
   * View home timeline
   */
  public suspend fun getTimelineHome(
    excludeDirect: Boolean? = null,
    excludeQuotes: Boolean? = null,
    excludeReblogs: Boolean? = null,
    excludeReplies: Boolean? = null,
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetTimelineHomeResponse

  @Serializable
  public sealed class GetTimelineHomeResponse : OperationResponse<Any?> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTimelineHomeResponseSuccess200(
    override val body: List<Status>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseSuccess<Any?> {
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
  public data class GetTimelineHomeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseSuccess<Any?> {
    override val body: Unit
      get() = Unit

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
  public data class GetTimelineHomeResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTimelineHomeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTimelineHomeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTimelineHomeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineHomeResponse(),
      OperationResponseUnknownFailure
}

public fun TimelinesApiV1TimelinesHomeGetClient(configuration: ClientConfiguration = defaultClientConfiguration): TimelinesApiV1TimelinesHomeGetClient = DefaultTimelinesApiV1TimelinesHomeGetClient(configuration)

public class DefaultTimelinesApiV1TimelinesHomeGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TimelinesApiV1TimelinesHomeGetClient {
  override suspend fun getTimelineHome(
    excludeDirect: Boolean?,
    excludeQuotes: Boolean?,
    excludeReblogs: Boolean?,
    excludeReplies: Boolean?,
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponse {
    try {
      val response = configuration.client.`get`("api/v1/timelines/home") {
        url {
          if (excludeDirect != null) {
            parameters.append("exclude_direct", excludeDirect.toString())
          }
          if (excludeQuotes != null) {
            parameters.append("exclude_quotes", excludeQuotes.toString())
          }
          if (excludeReblogs != null) {
            parameters.append("exclude_reblogs", excludeReblogs.toString())
          }
          if (excludeReplies != null) {
            parameters.append("exclude_replies", excludeReplies.toString())
          }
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
        200 -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseSuccess200(response.body<List<Status>>(), response.headers)
        206 -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseSuccess(response.headers)
        401, 404, 429, 503 -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseFailure401(response.body<Error>(), response.headers)
        410 -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseFailure410(response.headers)
        422 -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TimelinesApiV1TimelinesHomeGetClient.GetTimelineHomeResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
