package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsRequestsAcceptPost.client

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

public interface NotificationsApiV1NotificationsRequestsAcceptPostClient {
  /**
   * Accept multiple notification requests
   */
  public suspend fun createNotificationRequestAccept(): CreateNotificationRequestAcceptResponse

  @Serializable
  public sealed class CreateNotificationRequestAcceptResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateNotificationRequestAcceptResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationRequestAcceptResponse(),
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
  public data class CreateNotificationRequestAcceptResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationRequestAcceptResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateNotificationRequestAcceptResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationRequestAcceptResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateNotificationRequestAcceptResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationRequestAcceptResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreateNotificationRequestAcceptResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNotificationRequestAcceptResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsRequestsAcceptPostClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsRequestsAcceptPostClient = DefaultNotificationsApiV1NotificationsRequestsAcceptPostClient(configuration)

public class DefaultNotificationsApiV1NotificationsRequestsAcceptPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsRequestsAcceptPostClient {
  override suspend fun createNotificationRequestAccept(): NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponse {
    try {
      val response = configuration.client.post("api/v1/notifications/requests/accept") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseSuccess(response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsRequestsAcceptPostClient.CreateNotificationRequestAcceptResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
