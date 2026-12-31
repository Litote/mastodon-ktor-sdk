package org.litote.mastodon.ktor.sdk.statusesApiV1StatusesIdQuotesQuotingStatusIdRevokePost.client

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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model.Status

public interface StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient {
  /**
   * Revoke a quote post
   */
  public suspend fun postStatusQuoteRevoke(id: String, quotingStatusId: String): PostStatusQuoteRevokeResponse

  @Serializable
  public sealed class PostStatusQuoteRevokeResponse : OperationResponse<Status> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostStatusQuoteRevokeResponseSuccess(
    override val body: Status,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusQuoteRevokeResponse(),
      OperationResponseSuccess<Status> {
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
  public data class PostStatusQuoteRevokeResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusQuoteRevokeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostStatusQuoteRevokeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusQuoteRevokeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostStatusQuoteRevokeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusQuoteRevokeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostStatusQuoteRevokeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostStatusQuoteRevokeResponse(),
      OperationResponseUnknownFailure
}

public fun StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient(configuration: ClientConfiguration = defaultClientConfiguration): StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient = DefaultStatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient(configuration)

public class DefaultStatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient {
  override suspend fun postStatusQuoteRevoke(id: String, quotingStatusId: String): StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponse {
    try {
      val response = configuration.client.post("api/v1/statuses/{id}/quotes/{quoting_status_id}/revoke".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{quoting_status_id}", "/${quotingStatusId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseSuccess(response.body<Status>(), response.headers)
        401, 403, 404, 429, 503 -> StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseFailure401(response.body<Error>(), response.headers)
        410 -> StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseFailure410(response.headers)
        422 -> StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StatusesApiV1StatusesIdQuotesQuotingStatusIdRevokePostClient.PostStatusQuoteRevokeResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
