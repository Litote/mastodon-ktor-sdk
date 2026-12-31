package org.litote.mastodon.ktor.sdk.listsApiV1ListsIdGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.Unit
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
import kotlin.collections.List as CollectionsList
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidlistsgetDaf64318.model.List as ModelList

public interface ListsApiV1ListsIdGetClient {
  /**
   * Show a single list
   */
  public suspend fun getList(id: String): GetListResponse

  @Serializable
  public sealed class GetListResponse : OperationResponse<ModelList> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetListResponseSuccess(
    override val body: ModelList,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseSuccess<ModelList> {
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
  public data class GetListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetListResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetListResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetListResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseUnknownFailure
}

public fun ListsApiV1ListsIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsApiV1ListsIdGetClient = DefaultListsApiV1ListsIdGetClient(configuration)

public class DefaultListsApiV1ListsIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsApiV1ListsIdGetClient {
  override suspend fun getList(id: String): ListsApiV1ListsIdGetClient.GetListResponse {
    try {
      val response = configuration.client.`get`("api/v1/lists/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ListsApiV1ListsIdGetClient.GetListResponseSuccess(response.body<ModelList>(), response.headers)
        401, 404, 429, 503 -> ListsApiV1ListsIdGetClient.GetListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsApiV1ListsIdGetClient.GetListResponseFailure410(response.headers)
        422 -> ListsApiV1ListsIdGetClient.GetListResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsApiV1ListsIdGetClient.GetListResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsApiV1ListsIdGetClient.GetListResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: CollectionsList<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
