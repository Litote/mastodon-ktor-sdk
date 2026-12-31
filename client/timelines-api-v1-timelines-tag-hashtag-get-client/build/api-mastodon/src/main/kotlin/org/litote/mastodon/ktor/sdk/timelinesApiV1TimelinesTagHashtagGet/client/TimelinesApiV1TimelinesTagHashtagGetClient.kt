package org.litote.mastodon.ktor.sdk.timelinesApiV1TimelinesTagHashtagGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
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

public interface TimelinesApiV1TimelinesTagHashtagGetClient {
  /**
   * View hashtag timeline
   */
  public suspend fun getTimelineTagByHashtag(
    hashtag: String,
    all: List<String>? = null,
    any: List<String>? = null,
    limit: Long? = 20,
    local: Boolean? = false,
    maxId: String? = null,
    minId: String? = null,
    none: List<String>? = null,
    onlyMedia: Boolean? = false,
    remote: Boolean? = false,
    sinceId: String? = null,
  ): GetTimelineTagByHashtagResponse

  @Serializable
  public sealed class GetTimelineTagByHashtagResponse : OperationResponse<List<Status>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTimelineTagByHashtagResponseSuccess(
    override val body: List<Status>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineTagByHashtagResponse(),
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
  public data class GetTimelineTagByHashtagResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineTagByHashtagResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTimelineTagByHashtagResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineTagByHashtagResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTimelineTagByHashtagResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineTagByHashtagResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTimelineTagByHashtagResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTimelineTagByHashtagResponse(),
      OperationResponseUnknownFailure
}

public fun TimelinesApiV1TimelinesTagHashtagGetClient(configuration: ClientConfiguration = defaultClientConfiguration): TimelinesApiV1TimelinesTagHashtagGetClient = DefaultTimelinesApiV1TimelinesTagHashtagGetClient(configuration)

public class DefaultTimelinesApiV1TimelinesTagHashtagGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TimelinesApiV1TimelinesTagHashtagGetClient {
  override suspend fun getTimelineTagByHashtag(
    hashtag: String,
    all: List<String>?,
    any: List<String>?,
    limit: Long?,
    local: Boolean?,
    maxId: String?,
    minId: String?,
    none: List<String>?,
    onlyMedia: Boolean?,
    remote: Boolean?,
    sinceId: String?,
  ): TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponse {
    try {
      val response = configuration.client.`get`("api/v1/timelines/tag/{hashtag}".replace("/{hashtag}", "/${hashtag.encodeURLPathPart()}")) {
        url {
          if (all != null) {
            parameters.appendAll("all", all)
          }
          if (any != null) {
            parameters.appendAll("any", any)
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (local != null) {
            parameters.append("local", local.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (minId != null) {
            parameters.append("min_id", minId)
          }
          if (none != null) {
            parameters.appendAll("none", none)
          }
          if (onlyMedia != null) {
            parameters.append("only_media", onlyMedia.toString())
          }
          if (remote != null) {
            parameters.append("remote", remote.toString())
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseSuccess(response.body<List<Status>>(), response.headers)
        401, 404, 429, 503 -> TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseFailure401(response.body<Error>(), response.headers)
        410 -> TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseFailure410(response.headers)
        422 -> TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TimelinesApiV1TimelinesTagHashtagGetClient.GetTimelineTagByHashtagResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
