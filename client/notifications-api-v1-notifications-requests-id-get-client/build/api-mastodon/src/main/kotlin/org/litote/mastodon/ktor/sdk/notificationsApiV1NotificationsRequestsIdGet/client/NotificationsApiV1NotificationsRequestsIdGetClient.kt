package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsRequestsIdGet.client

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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedNotificationsapiv1notificationsrequestsget7fa167cd.model.NotificationRequest

public interface NotificationsApiV1NotificationsRequestsIdGetClient {
  /**
   * Get a single notification request
   */
  public suspend fun getNotificationRequest(id: String): GetNotificationRequestResponse

  @Serializable
  public sealed class GetNotificationRequestResponse : OperationResponse<NotificationRequest> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationRequestResponseSuccess(
    override val body: NotificationRequest,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationRequestResponse(),
      OperationResponseSuccess<NotificationRequest> {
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
  public data class GetNotificationRequestResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationRequestResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetNotificationRequestResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationRequestResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetNotificationRequestResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationRequestResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetNotificationRequestResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationRequestResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsRequestsIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsRequestsIdGetClient = DefaultNotificationsApiV1NotificationsRequestsIdGetClient(configuration)

public class DefaultNotificationsApiV1NotificationsRequestsIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsRequestsIdGetClient {
  override suspend fun getNotificationRequest(id: String): NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponse {
    try {
      val response = configuration.client.`get`("api/v1/notifications/requests/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseSuccess(response.body<NotificationRequest>(), response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsRequestsIdGetClient.GetNotificationRequestResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
