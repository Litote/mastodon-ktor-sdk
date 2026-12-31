package org.litote.mastodon.ktor.sdk.collectionsApiV1CollectionsIdGet.client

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
import org.litote.mastodon.ktor.sdk.model.CollectionWithAccounts
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface CollectionsApiV1CollectionsIdGetClient {
  /**
   * Get a single Collection
   */
  public suspend fun getCollection(id: String): GetCollectionResponse

  @Serializable
  public sealed class GetCollectionResponse : OperationResponse<CollectionWithAccounts> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetCollectionResponseSuccess(
    override val body: CollectionWithAccounts,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCollectionResponse(),
      OperationResponseSuccess<CollectionWithAccounts> {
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
  public data class GetCollectionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCollectionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetCollectionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCollectionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetCollectionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCollectionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetCollectionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCollectionResponse(),
      OperationResponseUnknownFailure
}

public fun CollectionsApiV1CollectionsIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): CollectionsApiV1CollectionsIdGetClient = DefaultCollectionsApiV1CollectionsIdGetClient(configuration)

public class DefaultCollectionsApiV1CollectionsIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CollectionsApiV1CollectionsIdGetClient {
  override suspend fun getCollection(id: String): CollectionsApiV1CollectionsIdGetClient.GetCollectionResponse {
    try {
      val response = configuration.client.`get`("api/v1/collections/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseSuccess(response.body<CollectionWithAccounts>(), response.headers)
        401, 404, 429, 503 -> CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseFailure401(response.body<Error>(), response.headers)
        410 -> CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseFailure410(response.headers)
        422 -> CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CollectionsApiV1CollectionsIdGetClient.GetCollectionResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
