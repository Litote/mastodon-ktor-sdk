package org.litote.mastodon.ktor.sdk.filtersApiV2FiltersKeywordsIdGet.client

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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA62bde0c.model.FilterKeyword

public interface FiltersApiV2FiltersKeywordsIdGetClient {
  /**
   * View a single keyword
   */
  public suspend fun getFilterKeywordV2(id: String): GetFilterKeywordV2Response

  @Serializable
  public sealed class GetFilterKeywordV2Response : OperationResponse<FilterKeyword> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFilterKeywordV2ResponseSuccess(
    override val body: FilterKeyword,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordV2Response(),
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
  public data class GetFilterKeywordV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFilterKeywordV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFilterKeywordV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFilterKeywordV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordV2Response(),
      OperationResponseUnknownFailure
}

public fun FiltersApiV2FiltersKeywordsIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): FiltersApiV2FiltersKeywordsIdGetClient = DefaultFiltersApiV2FiltersKeywordsIdGetClient(configuration)

public class DefaultFiltersApiV2FiltersKeywordsIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FiltersApiV2FiltersKeywordsIdGetClient {
  override suspend fun getFilterKeywordV2(id: String): FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2Response {
    try {
      val response = configuration.client.`get`("api/v2/filters/keywords/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseSuccess(response.body<FilterKeyword>(), response.headers)
        401, 404, 429, 503 -> FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseFailure410(response.headers)
        422 -> FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersApiV2FiltersKeywordsIdGetClient.GetFilterKeywordV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
