package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsCollectionIdItemsIdDelete.client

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

public interface CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient {
  /**
   * Remove account from a Collection
   */
  public suspend fun deleteCollectionItem(collectionId: String, id: String): DeleteCollectionItemResponse

  @Serializable
  public sealed class DeleteCollectionItemResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteCollectionItemResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteCollectionItemResponse(),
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
  public data class DeleteCollectionItemResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteCollectionItemResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteCollectionItemResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteCollectionItemResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteCollectionItemResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteCollectionItemResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteCollectionItemResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteCollectionItemResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient = DefaultCollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient(configuration)

public class DefaultCollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient {
  override suspend fun deleteCollectionItem(collectionId: String, id: String): CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponse {
    try {
      val response = configuration.client.delete("api/v1/collections/{collection_id}/items/{id}".replace("/{collection_id}", "/${collectionId.encodeURLPathPart()}").replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseFailure410(response.headers)
        422 -> CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseFailure(response.body<ValidationError>(), response.headers)
        else -> CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsCollectionIdItemsIdDeleteClient.DeleteCollectionItemResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
