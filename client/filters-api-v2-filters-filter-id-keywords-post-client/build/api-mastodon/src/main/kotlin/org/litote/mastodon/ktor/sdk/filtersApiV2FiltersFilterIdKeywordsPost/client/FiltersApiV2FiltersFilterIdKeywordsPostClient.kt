package org.litote.mastodon.ktor.sdk.filtersApiV2FiltersFilterIdKeywordsPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA62bde0c.model.FilterKeyword

public interface FiltersApiV2FiltersFilterIdKeywordsPostClient {
  /**
   * Add a keyword to a filter
   */
  public suspend fun postFilterKeywordsV2(request: PostFilterKeywordsV2Request, filterId: String): PostFilterKeywordsV2Response

  @Serializable
  public data class PostFilterKeywordsV2Request(
    public val keyword: String,
    @SerialName("whole_word")
    public val wholeWord: Boolean? = null,
  )

  @Serializable
  public sealed class PostFilterKeywordsV2Response : OperationResponse<FilterKeyword> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostFilterKeywordsV2ResponseSuccess(
    override val body: FilterKeyword,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseSuccess<FilterKeyword> {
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
  public data class PostFilterKeywordsV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostFilterKeywordsV2ResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostFilterKeywordsV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseUnknownFailure
}

public fun FiltersApiV2FiltersFilterIdKeywordsPostClient(configuration: ClientConfiguration = defaultClientConfiguration): FiltersApiV2FiltersFilterIdKeywordsPostClient = DefaultFiltersApiV2FiltersFilterIdKeywordsPostClient(configuration)

public class DefaultFiltersApiV2FiltersFilterIdKeywordsPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FiltersApiV2FiltersFilterIdKeywordsPostClient {
  override suspend fun postFilterKeywordsV2(request: FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2Request, filterId: String): FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2Response {
    try {
      val response = configuration.client.post("api/v2/filters/{filter_id}/keywords".replace("/{filter_id}", "/${filterId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2ResponseSuccess(response.body<FilterKeyword>(), response.headers)
        401, 404, 422, 429, 503 -> FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2ResponseFailure(response.headers)
        else -> FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersApiV2FiltersFilterIdKeywordsPostClient.PostFilterKeywordsV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
