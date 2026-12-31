package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsRequestsIdAcceptPost.client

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

public interface NotificationsApiV1NotificationsRequestsIdAcceptPostClient {
  /**
   * Accept a single notification request
   */
  public suspend fun postNotificationRequestAccept(id: String): PostNotificationRequestAcceptResponse

  @Serializable
  public sealed class PostNotificationRequestAcceptResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostNotificationRequestAcceptResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationRequestAcceptResponse(),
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
  public data class PostNotificationRequestAcceptResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationRequestAcceptResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostNotificationRequestAcceptResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationRequestAcceptResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostNotificationRequestAcceptResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationRequestAcceptResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostNotificationRequestAcceptResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationRequestAcceptResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsRequestsIdAcceptPostClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsRequestsIdAcceptPostClient = DefaultNotificationsApiV1NotificationsRequestsIdAcceptPostClient(configuration)

public class DefaultNotificationsApiV1NotificationsRequestsIdAcceptPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsRequestsIdAcceptPostClient {
  override suspend fun postNotificationRequestAccept(id: String): NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponse {
    try {
      val response = configuration.client.post("api/v1/notifications/requests/{id}/accept".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseSuccess(response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsRequestsIdAcceptPostClient.PostNotificationRequestAcceptResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
