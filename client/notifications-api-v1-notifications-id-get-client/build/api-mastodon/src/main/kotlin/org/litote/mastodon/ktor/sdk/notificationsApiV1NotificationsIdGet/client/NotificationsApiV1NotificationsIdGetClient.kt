package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsIdGet.client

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
import org.litote.mastodon.ktor.sdk.sharedNotificationsapiv1notificationsgetE402785c.model.Notification

public interface NotificationsApiV1NotificationsIdGetClient {
  /**
   * Get a single notification
   */
  public suspend fun getNotification(id: String, supportedTypes: List<String>? = null): GetNotificationResponse

  @Serializable
  public sealed class GetNotificationResponse : OperationResponse<Notification> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationResponseSuccess(
    override val body: Notification,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseSuccess<Notification> {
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
  public data class GetNotificationResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetNotificationResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetNotificationResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetNotificationResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsIdGetClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsIdGetClient = DefaultNotificationsApiV1NotificationsIdGetClient(configuration)

public class DefaultNotificationsApiV1NotificationsIdGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsIdGetClient {
  override suspend fun getNotification(id: String, supportedTypes: List<String>?): NotificationsApiV1NotificationsIdGetClient.GetNotificationResponse {
    try {
      val response = configuration.client.`get`("api/v1/notifications/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (supportedTypes != null) {
            parameters.appendAll("supported_types", supportedTypes)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseSuccess(response.body<Notification>(), response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsIdGetClient.GetNotificationResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
