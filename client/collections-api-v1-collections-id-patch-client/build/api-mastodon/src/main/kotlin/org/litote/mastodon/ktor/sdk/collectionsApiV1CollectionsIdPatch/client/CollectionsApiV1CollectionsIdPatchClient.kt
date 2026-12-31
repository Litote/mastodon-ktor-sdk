package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsIdPatch.client

import io.ktor.client.call.body
import io.ktor.client.request.patch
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
import org.litote.mastodon.ktor.sdk.sharedCollectionsapiv1collectionsidpatch654d9ab6.model.CustomError422
import org.litote.mastodon.ktor.sdk.sharedCollectionsapiv1collectionsidpatch654d9ab6.model.WrappedCollection

public interface CollectionsApiV1CollectionsIdPatchClient {
  /**
   * Update a Collection
   */
  public suspend fun updateCollection(request: UpdateCollectionRequest? = null, id: String): UpdateCollectionResponse

  @Serializable
  public data class UpdateCollectionRequest(
    public val description: String? = null,
    public val discoverable: Boolean? = null,
    public val language: String? = null,
    public val name: String? = null,
    public val sensitive: Boolean? = null,
    @SerialName("tag_name")
    public val tagName: String? = null,
  )

  @Serializable
  public sealed class UpdateCollectionResponse : OperationResponse<WrappedCollection> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateCollectionResponseSuccess(
    override val body: WrappedCollection,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateCollectionResponse(),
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
  public data class UpdateCollectionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateCollectionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateCollectionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateCollectionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateCollectionResponseFailure(
    override val body: CustomError422,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateCollectionResponse(),
      OperationResponseFailure<CustomError422>

  @Serializable
  public data class UpdateCollectionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateCollectionResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsIdPatchClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsIdPatchClient = DefaultCollectionsApiV1CollectionsIdPatchClient(configuration)

public class DefaultCollectionsApiV1CollectionsIdPatchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsIdPatchClient {
  override suspend fun updateCollection(request: CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionRequest?, id: String): CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponse {
    try {
      val response = configuration.client.patch("api/v1/collections/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseSuccess(response.body<WrappedCollection>(), response.headers)
        401, 403, 404, 429, 503 -> CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseFailure410(response.headers)
        422 -> CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseFailure(response.body<CustomError422>(), response.headers)
        else -> CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsIdPatchClient.UpdateCollectionResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
