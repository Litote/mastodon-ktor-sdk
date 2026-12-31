package org.litote.mastodon.ktor.sdk.featuredTagsApiV1FeaturedTagsIdDelete.client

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

public interface FeaturedTagsApiV1FeaturedTagsIdDeleteClient {
  /**
   * Unfeature a tag
   */
  public suspend fun deleteFeaturedTag(id: String): DeleteFeaturedTagResponse

  @Serializable
  public sealed class DeleteFeaturedTagResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFeaturedTagResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFeaturedTagResponse(),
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
  public data class DeleteFeaturedTagResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFeaturedTagResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteFeaturedTagResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFeaturedTagResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFeaturedTagResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFeaturedTagResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteFeaturedTagResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFeaturedTagResponse(),
      OperationResponseUnknownFailure
}

public fun FeaturedTagsApiV1FeaturedTagsIdDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): FeaturedTagsApiV1FeaturedTagsIdDeleteClient = DefaultFeaturedTagsApiV1FeaturedTagsIdDeleteClient(configuration)

public class DefaultFeaturedTagsApiV1FeaturedTagsIdDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FeaturedTagsApiV1FeaturedTagsIdDeleteClient {
  override suspend fun deleteFeaturedTag(id: String): FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponse {
    try {
      val response = configuration.client.delete("api/v1/featured_tags/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseSuccess(response.headers)
        401, 404, 429, 503 -> FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseFailure401(response.body<Error>(), response.headers)
        410 -> FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseFailure410(response.headers)
        422 -> FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FeaturedTagsApiV1FeaturedTagsIdDeleteClient.DeleteFeaturedTagResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
