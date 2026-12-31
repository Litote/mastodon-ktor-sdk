package org.litote.mastodon.ktor.sdk.searchApiV2SearchGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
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
import org.litote.mastodon.ktor.sdk.model.Search
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface SearchApiV2SearchGetClient {
  /**
   * Perform a search
   */
  public suspend fun getSearchV2(
    q: String,
    accountId: String? = null,
    excludeUnreviewed: Boolean? = false,
    following: Boolean? = false,
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    offset: Long? = null,
    resolve: Boolean? = null,
    type: String? = null,
  ): GetSearchV2Response

  @Serializable
  public sealed class GetSearchV2Response : OperationResponse<Search> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSearchV2ResponseSuccess(
    override val body: Search,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchV2Response(),
      OperationResponseSuccess<Search> {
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
  public data class GetSearchV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetSearchV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetSearchV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetSearchV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchV2Response(),
      OperationResponseUnknownFailure
}

public fun SearchApiV2SearchGetClient(configuration: ClientConfiguration = defaultClientConfiguration): SearchApiV2SearchGetClient = DefaultSearchApiV2SearchGetClient(configuration)

public class DefaultSearchApiV2SearchGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SearchApiV2SearchGetClient {
  override suspend fun getSearchV2(
    q: String,
    accountId: String?,
    excludeUnreviewed: Boolean?,
    following: Boolean?,
    limit: Long?,
    maxId: String?,
    minId: String?,
    offset: Long?,
    resolve: Boolean?,
    type: String?,
  ): SearchApiV2SearchGetClient.GetSearchV2Response {
    try {
      val response = configuration.client.`get`("api/v2/search") {
        url {
          parameters.append("q", q)
          if (accountId != null) {
            parameters.append("account_id", accountId)
          }
          if (excludeUnreviewed != null) {
            parameters.append("exclude_unreviewed", excludeUnreviewed.toString())
          }
          if (following != null) {
            parameters.append("following", following.toString())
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
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
          if (resolve != null) {
            parameters.append("resolve", resolve.toString())
          }
          if (type != null) {
            parameters.append("type", type)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> SearchApiV2SearchGetClient.GetSearchV2ResponseSuccess(response.body<Search>(), response.headers)
        401, 404, 429, 503 -> SearchApiV2SearchGetClient.GetSearchV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> SearchApiV2SearchGetClient.GetSearchV2ResponseFailure410(response.headers)
        422 -> SearchApiV2SearchGetClient.GetSearchV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> SearchApiV2SearchGetClient.GetSearchV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SearchApiV2SearchGetClient.GetSearchV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
