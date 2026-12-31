package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsCollectionIdItemsPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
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
import org.litote.mastodon.ktor.sdk.model.WrappedCollectionItem
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface CollectionsApiV1CollectionsCollectionIdItemsPostClient {
  /**
   * Add an account to a Collection
   */
  public suspend fun postCollectionItems(request: PostCollectionItemsRequest? = null, collectionId: String): PostCollectionItemsResponse

  @Serializable
  public data class PostCollectionItemsRequest(
    @SerialName("account_id")
    public val accountId: String? = null,
  )

  @Serializable
  public sealed class PostCollectionItemsResponse : OperationResponse<WrappedCollectionItem> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostCollectionItemsResponseSuccess(
    override val body: WrappedCollectionItem,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemsResponse(),
      OperationResponseSuccess<WrappedCollectionItem> {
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
  public data class PostCollectionItemsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostCollectionItemsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostCollectionItemsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostCollectionItemsResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsCollectionIdItemsPostClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsCollectionIdItemsPostClient = DefaultCollectionsApiV1CollectionsCollectionIdItemsPostClient(configuration)

public class DefaultCollectionsApiV1CollectionsCollectionIdItemsPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsCollectionIdItemsPostClient {
  override suspend fun postCollectionItems(request: CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsRequest?, collectionId: String): CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponse {
    try {
      val response = configuration.client.post("api/v1/collections/{collection_id}/items".replace("/{collection_id}", "/${collectionId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponseSuccess(response.body<WrappedCollectionItem>(), response.headers)
        401, 403, 404, 422, 429, 503 -> CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponseFailure(response.headers)
        else -> CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsCollectionIdItemsPostClient.PostCollectionItemsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
