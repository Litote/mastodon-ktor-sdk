package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsClearPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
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

public interface NotificationsApiV1NotificationsClearPostClient {
  /**
   * Dismiss all notifications
   */
  public suspend fun createNotificationClear(): CreateNotificationClearResponse

  @Serializable
  public sealed class CreateNotificationClearResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateNotificationClearResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationClearResponse(),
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
  public data class CreateNotificationClearResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationClearResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateNotificationClearResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationClearResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateNotificationClearResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationClearResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreateNotificationClearResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationClearResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsClearPostClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsClearPostClient = DefaultNotificationsApiV1NotificationsClearPostClient(configuration)

public class DefaultNotificationsApiV1NotificationsClearPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsClearPostClient {
  override suspend fun createNotificationClear(): NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponse {
    try {
      val response = configuration.client.post("api/v1/notifications/clear") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseSuccess(response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsClearPostClient.CreateNotificationClearResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
