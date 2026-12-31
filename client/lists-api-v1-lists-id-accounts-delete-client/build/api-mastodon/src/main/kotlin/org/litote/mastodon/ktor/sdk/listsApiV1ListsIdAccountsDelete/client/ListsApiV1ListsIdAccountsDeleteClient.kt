package org.litote.mastodon.ktor.sdk.listsApiV1ListsIdAccountsDelete.client

import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface ListsApiV1ListsIdAccountsDeleteClient {
  /**
   * Remove accounts from list
   */
  public suspend fun deleteListAccounts(request: DeleteListAccountsRequest, id: String): DeleteListAccountsResponse

  @Serializable
  public data class DeleteListAccountsRequest(
    @SerialName("account_ids")
    public val accountIds: List<String>,
  )

  @Serializable
  public sealed class DeleteListAccountsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteListAccountsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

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
  public data class DeleteListAccountsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteListAccountsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteListAccountsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteListAccountsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseUnknownFailure
}

public fun ListsApiV1ListsIdAccountsDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsApiV1ListsIdAccountsDeleteClient = DefaultListsApiV1ListsIdAccountsDeleteClient(configuration)

public class DefaultListsApiV1ListsIdAccountsDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsApiV1ListsIdAccountsDeleteClient {
  override suspend fun deleteListAccounts(request: ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsRequest, id: String): ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponse {
    try {
      val response = configuration.client.delete("api/v1/lists/{id}/accounts".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseSuccess(response.headers)
        401, 404, 429, 503 -> ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseFailure410(response.headers)
        422 -> ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsApiV1ListsIdAccountsDeleteClient.DeleteListAccountsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
