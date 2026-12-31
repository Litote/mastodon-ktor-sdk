package org.litote.mastodon.ktor.sdk.listsApiV1ListsGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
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

public interface ListsApiV1ListsGetClient {
  /**
   * View your lists
   */
  public suspend fun getLists(): GetListsResponse

  @Serializable
  public sealed class GetListsResponse : OperationResponse<CollectionsList<ModelList>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetListsResponseSuccess(
    override val body: CollectionsList<ModelList>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseSuccess<CollectionsList<ModelList>> {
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
  public data class GetListsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetListsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetListsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetListsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseUnknownFailure
}

public fun ListsApiV1ListsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsApiV1ListsGetClient = DefaultListsApiV1ListsGetClient(configuration)

public class DefaultListsApiV1ListsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsApiV1ListsGetClient {
  override suspend fun getLists(): ListsApiV1ListsGetClient.GetListsResponse {
    try {
      val response = configuration.client.`get`("api/v1/lists") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ListsApiV1ListsGetClient.GetListsResponseSuccess(response.body<CollectionsList<ModelList>>(), response.headers)
        401, 404, 429, 503 -> ListsApiV1ListsGetClient.GetListsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsApiV1ListsGetClient.GetListsResponseFailure410(response.headers)
        422 -> ListsApiV1ListsGetClient.GetListsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsApiV1ListsGetClient.GetListsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsApiV1ListsGetClient.GetListsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: CollectionsList<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
