package org.litote.mastodon.ktor.sdk.statusesApiV1StatusesIdInteractionPolicyPut.client

import io.ktor.client.call.body
import io.ktor.client.request.put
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model.Status

public interface StatusesApiV1StatusesIdInteractionPolicyPutClient {
  /**
   * Edit a status' interaction policies
   */
  public suspend fun updateStatusInteractionPolicy(request: UpdateStatusInteractionPolicyRequest? = null, id: String): UpdateStatusInteractionPolicyResponse

  @Serializable
  public data class UpdateStatusInteractionPolicyRequest(
    @SerialName("quote_approval_policy")
    public val quoteApprovalPolicy: String? = null,
  )

  @Serializable
  public sealed class UpdateStatusInteractionPolicyResponse : OperationResponse<Status> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateStatusInteractionPolicyResponseSuccess(
    override val body: Status,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStatusInteractionPolicyResponse(),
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
  public data class UpdateStatusInteractionPolicyResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStatusInteractionPolicyResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateStatusInteractionPolicyResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStatusInteractionPolicyResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateStatusInteractionPolicyResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStatusInteractionPolicyResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class UpdateStatusInteractionPolicyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateStatusInteractionPolicyResponse(),
      OperationResponseUnknownFailure
}

public fun StatusesApiV1StatusesIdInteractionPolicyPutClient(configuration: ClientConfiguration = defaultClientConfiguration): StatusesApiV1StatusesIdInteractionPolicyPutClient = DefaultStatusesApiV1StatusesIdInteractionPolicyPutClient(configuration)

public class DefaultStatusesApiV1StatusesIdInteractionPolicyPutClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : StatusesApiV1StatusesIdInteractionPolicyPutClient {
  override suspend fun updateStatusInteractionPolicy(request: StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyRequest?, id: String): StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponse {
    try {
      val response = configuration.client.put("api/v1/statuses/{id}/interaction_policy".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseSuccess(response.body<Status>(), response.headers)
        401, 404, 429, 503 -> StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseFailure401(response.body<Error>(), response.headers)
        410 -> StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseFailure410(response.headers)
        422 -> StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseFailure(response.body<ValidationError>(), response.headers)
        else -> StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return StatusesApiV1StatusesIdInteractionPolicyPutClient.UpdateStatusInteractionPolicyResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
