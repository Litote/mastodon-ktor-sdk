package org.litote.mastodon.ktor.sdk.listsApiV1ListsIdDelete.client

import io.ktor.client.call.body
import io.ktor.client.request.delete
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

public interface ListsApiV1ListsIdDeleteClient {
  /**
   * Delete a list
   */
  public suspend fun deleteList(id: String): DeleteListResponse

  @Serializable
  public sealed class DeleteListResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteListResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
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
  public data class DeleteListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteListResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteListResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteListResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseUnknownFailure
}

public fun ListsApiV1ListsIdDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsApiV1ListsIdDeleteClient = DefaultListsApiV1ListsIdDeleteClient(configuration)

public class DefaultListsApiV1ListsIdDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsApiV1ListsIdDeleteClient {
  override suspend fun deleteList(id: String): ListsApiV1ListsIdDeleteClient.DeleteListResponse {
    try {
      val response = configuration.client.delete("api/v1/lists/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ListsApiV1ListsIdDeleteClient.DeleteListResponseSuccess(response.headers)
        401, 404, 429, 503 -> ListsApiV1ListsIdDeleteClient.DeleteListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsApiV1ListsIdDeleteClient.DeleteListResponseFailure410(response.headers)
        422 -> ListsApiV1ListsIdDeleteClient.DeleteListResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsApiV1ListsIdDeleteClient.DeleteListResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsApiV1ListsIdDeleteClient.DeleteListResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
