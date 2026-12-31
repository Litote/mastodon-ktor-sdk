package org.litote.mastodon.ktor.sdk.notificationsApiV1NotificationsUnreadCountGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.Long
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
import org.litote.mastodon.ktor.sdk.sharedNotificationsapiv1notificationsunreadcountget188564c9.model.CountResponse

public interface NotificationsApiV1NotificationsUnreadCountGetClient {
  /**
   * Get the number of unread notifications
   */
  public suspend fun getNotificationUnreadCount(
    accountId: String? = null,
    excludeTypes: List<String>? = null,
    limit: Long? = 100,
    types: List<String>? = null,
  ): GetNotificationUnreadCountResponse

  @Serializable
  public sealed class GetNotificationUnreadCountResponse : OperationResponse<CountResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationUnreadCountResponseSuccess(
    override val body: CountResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationUnreadCountResponse(),
      OperationResponseSuccess<CountResponse> {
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
  public data class GetNotificationUnreadCountResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationUnreadCountResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetNotificationUnreadCountResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationUnreadCountResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetNotificationUnreadCountResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationUnreadCountResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetNotificationUnreadCountResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationUnreadCountResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV1NotificationsUnreadCountGetClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV1NotificationsUnreadCountGetClient = DefaultNotificationsApiV1NotificationsUnreadCountGetClient(configuration)

public class DefaultNotificationsApiV1NotificationsUnreadCountGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV1NotificationsUnreadCountGetClient {
  override suspend fun getNotificationUnreadCount(
    accountId: String?,
    excludeTypes: List<String>?,
    limit: Long?,
    types: List<String>?,
  ): NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponse {
    try {
      val response = configuration.client.`get`("api/v1/notifications/unread_count") {
        url {
          if (accountId != null) {
            parameters.append("account_id", accountId)
          }
          if (excludeTypes != null) {
            parameters.appendAll("exclude_types", excludeTypes)
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (types != null) {
            parameters.appendAll("types", types)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseSuccess(response.body<CountResponse>(), response.headers)
        401, 404, 429, 503 -> NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseFailure410(response.headers)
        422 -> NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV1NotificationsUnreadCountGetClient.GetNotificationUnreadCountResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
