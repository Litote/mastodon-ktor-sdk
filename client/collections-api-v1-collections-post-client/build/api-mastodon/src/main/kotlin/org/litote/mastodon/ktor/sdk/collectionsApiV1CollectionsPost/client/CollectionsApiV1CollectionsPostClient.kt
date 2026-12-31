package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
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
import org.litote.mastodon.ktor.sdk.sharedCollectionsapiv1collectionsidpatch654d9ab6.model.CustomError422
import org.litote.mastodon.ktor.sdk.sharedCollectionsapiv1collectionsidpatch654d9ab6.model.WrappedCollection

public interface CollectionsApiV1CollectionsPostClient {
  /**
   * Create a Collection
   */
  public suspend fun createCollection(request: CreateCollectionRequest): CreateCollectionResponse

  @Serializable
  public data class CreateCollectionRequest(
    @SerialName("account_ids")
    public val accountIds: List<String>? = null,
    public val description: String? = null,
    public val discoverable: Boolean? = null,
    public val language: String? = null,
    public val name: String,
    public val sensitive: Boolean? = null,
    @SerialName("tag_name")
    public val tagName: String? = null,
  )

  @Serializable
  public sealed class CreateCollectionResponse : OperationResponse<WrappedCollection> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateCollectionResponseSuccess(
    override val body: WrappedCollection,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCollectionResponse(),
      OperationResponseSuccess<WrappedCollection> {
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
  public data class CreateCollectionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCollectionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateCollectionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCollectionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateCollectionResponseFailure(
    override val body: CustomError422,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCollectionResponse(),
      OperationResponseFailure<CustomError422>

  @Serializable
  public data class CreateCollectionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCollectionResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsPostClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsPostClient = DefaultCollectionsApiV1CollectionsPostClient(configuration)

public class DefaultCollectionsApiV1CollectionsPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsPostClient {
  override suspend fun createCollection(request: CollectionsApiV1CollectionsPostClient.CreateCollectionRequest): CollectionsApiV1CollectionsPostClient.CreateCollectionResponse {
    try {
      val response = configuration.client.post("api/v1/collections") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsPostClient.CreateCollectionResponseSuccess(response.body<WrappedCollection>(), response.headers)
        401, 404, 429, 503 -> CollectionsApiV1CollectionsPostClient.CreateCollectionResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsPostClient.CreateCollectionResponseFailure410(response.headers)
        422 -> CollectionsApiV1CollectionsPostClient.CreateCollectionResponseFailure(response.body<CustomError422>(), response.headers)
        else -> CollectionsApiV1CollectionsPostClient.CreateCollectionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsPostClient.CreateCollectionResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
