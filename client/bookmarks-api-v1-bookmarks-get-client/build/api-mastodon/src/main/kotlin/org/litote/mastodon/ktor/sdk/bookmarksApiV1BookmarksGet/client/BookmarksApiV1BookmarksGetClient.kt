package org.litote.mastodon.ktor.sdk.bookmarksApiV1BookmarksGet.client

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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model.Status

public interface BookmarksApiV1BookmarksGetClient {
  /**
   * View bookmarked statuses
   */
  public suspend fun getBookmarks(
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetBookmarksResponse

  @Serializable
  public sealed class GetBookmarksResponse : OperationResponse<List<Status>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetBookmarksResponseSuccess(
    override val body: List<Status>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBookmarksResponse(),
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
  public data class GetBookmarksResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBookmarksResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetBookmarksResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBookmarksResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetBookmarksResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBookmarksResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetBookmarksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBookmarksResponse(),
      OperationResponseUnknownFailure
}

public fun BookmarksApiV1BookmarksGetClient(configuration: ClientConfiguration = defaultClientConfiguration): BookmarksApiV1BookmarksGetClient = DefaultBookmarksApiV1BookmarksGetClient(configuration)

public class DefaultBookmarksApiV1BookmarksGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : BookmarksApiV1BookmarksGetClient {
  override suspend fun getBookmarks(
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): BookmarksApiV1BookmarksGetClient.GetBookmarksResponse {
    try {
      val response = configuration.client.`get`("api/v1/bookmarks") {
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
        200 -> BookmarksApiV1BookmarksGetClient.GetBookmarksResponseSuccess(response.body<List<Status>>(), response.headers)
        401, 404, 429, 503 -> BookmarksApiV1BookmarksGetClient.GetBookmarksResponseFailure401(response.body<Error>(), response.headers)
        410 -> BookmarksApiV1BookmarksGetClient.GetBookmarksResponseFailure410(response.headers)
        422 -> BookmarksApiV1BookmarksGetClient.GetBookmarksResponseFailure(response.body<ValidationError>(), response.headers)
        else -> BookmarksApiV1BookmarksGetClient.GetBookmarksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return BookmarksApiV1BookmarksGetClient.GetBookmarksResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
