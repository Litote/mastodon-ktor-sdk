package org.litote.mastodon.ktor.sdk.pushApiV1PushSubscriptionGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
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
import org.litote.mastodon.ktor.sdk.sharedPushapiv1pushsubscriptiongetEbb17244.model.WebPushSubscription

public interface PushApiV1PushSubscriptionGetClient {
  /**
   * Get current subscription
   */
  public suspend fun getPushSubscription(): GetPushSubscriptionResponse

  @Serializable
  public sealed class GetPushSubscriptionResponse : OperationResponse<WebPushSubscription> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPushSubscriptionResponseSuccess(
    override val body: WebPushSubscription,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseSuccess<WebPushSubscription> {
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
  public data class GetPushSubscriptionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPushSubscriptionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPushSubscriptionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetPushSubscriptionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseUnknownFailure
}

public fun PushApiV1PushSubscriptionGetClient(configuration: ClientConfiguration = defaultClientConfiguration): PushApiV1PushSubscriptionGetClient = DefaultPushApiV1PushSubscriptionGetClient(configuration)

public class DefaultPushApiV1PushSubscriptionGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PushApiV1PushSubscriptionGetClient {
  override suspend fun getPushSubscription(): PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponse {
    try {
      val response = configuration.client.`get`("api/v1/push/subscription") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseSuccess(response.body<WebPushSubscription>(), response.headers)
        401, 404, 429, 503 -> PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseFailure401(response.body<Error>(), response.headers)
        410 -> PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseFailure410(response.headers)
        422 -> PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PushApiV1PushSubscriptionGetClient.GetPushSubscriptionResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
