package org.litote.mastodon.ktor.sdk.statusesApiV1StatusesIdTranslatePost.client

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
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.model.Translation
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface StatusesApiV1StatusesIdTranslatePostClient {
  /**
   * Translate a status
   */
  public suspend fun postStatusTranslate(request: PostStatusTranslateRequest? = null, id: String): PostStatusTranslateResponse

  @Serializable
  public data class PostStatusTranslateRequest(
    public val lang: String? = null,
  )

  @Serializable
  public sealed class PostStatusTranslateResponse : OperationResponse<Translation> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostStatusTranslateResponseSuccess(
    override val body: Translation,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusTranslateResponse(),
      OperationResponseSuccess<Translation> {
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
  public data class PostStatusTranslateResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusTranslateResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostStatusTranslateResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusTranslateResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostStatusTranslateResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusTranslateResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostStatusTranslateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusTranslateResponse(),
      OperationResponseUnknownFailure
}

public fun StatusesApiV1StatusesIdTranslatePostClient(configuration: ClientConfiguration = defaultClientConfiguration): StatusesApiV1StatusesIdTranslatePostClient = DefaultStatusesApiV1StatusesIdTranslatePostClient(configuration)

public class DefaultStatusesApiV1StatusesIdTranslatePostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StatusesApiV1StatusesIdTranslatePostClient {
  override suspend fun postStatusTranslate(request: StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateRequest?, id: String): StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponse {
    try {
      val response = configuration.client.post("api/v1/statuses/{id}/translate".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseSuccess(response.body<Translation>(), response.headers)
        401, 403, 404, 429, 503 -> StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseFailure401(response.body<Error>(), response.headers)
        410 -> StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseFailure410(response.headers)
        422 -> StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseFailure(response.body<ValidationError>(), response.headers)
        else -> StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StatusesApiV1StatusesIdTranslatePostClient.PostStatusTranslateResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
