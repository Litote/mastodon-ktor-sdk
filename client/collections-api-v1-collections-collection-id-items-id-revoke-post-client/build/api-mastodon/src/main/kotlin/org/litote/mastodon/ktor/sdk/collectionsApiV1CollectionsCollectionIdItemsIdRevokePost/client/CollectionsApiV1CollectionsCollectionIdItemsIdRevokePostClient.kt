package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsCollectionIdItemsIdRevokePost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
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

public interface CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient {
  /**
   * Revoke inclusion in a Collection
   */
  public suspend fun postCollectionItemRevoke(collectionId: String, id: String): PostCollectionItemRevokeResponse

  @Serializable
  public sealed class PostCollectionItemRevokeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostCollectionItemRevokeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemRevokeResponse(),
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
  public data class PostCollectionItemRevokeResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemRevokeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostCollectionItemRevokeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemRevokeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostCollectionItemRevokeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemRevokeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostCollectionItemRevokeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemRevokeResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient = DefaultCollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient(configuration)

public class DefaultCollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient {
  override suspend fun postCollectionItemRevoke(collectionId: String, id: String): CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponse {
    try {
      val response = configuration.client.post("api/v1/collections/{collection_id}/items/{id}/revoke".replace("/{collection_id}", "/${collectionId.encodeURLPathPart()}").replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseFailure410(response.headers)
        422 -> CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsCollectionIdItemsIdRevokePostClient.PostCollectionItemRevokeResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
