package org.litote.mastodon.ktor.sdk.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.api.model.Error
import org.litote.mastodon.ktor.sdk.api.model.Notification
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.api.model.ValidationError

public interface NotificationsClient {
  /**
   * Get all notifications
   */
  public suspend fun getNotifications(
    accountId: String? = null,
    excludeTypes: List<NotificationTypeEnum>? = null,
    includeFiltered: Boolean? = false,
    limit: Long? = 40,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
    supportedTypes: List<String>? = null,
    types: List<NotificationTypeEnum>? = null,
  ): GetNotificationsResponse

  /**
   * Get a single notification
   */
  public suspend fun getNotification(id: String, supportedTypes: List<String>? = null): GetNotificationResponse

  /**
   * Dismiss a single notification
   */
  public suspend fun postNotificationDismiss(id: String): PostNotificationDismissResponse

  @Serializable
  public sealed class GetNotificationsResponse : OperationResponse<List<Notification>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNotificationsResponseSuccess(
    override val body: List<Notification>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseSuccess<List<Notification>> {
    /**
     * Pagination links for browsing older or newer results. Format: Link: <https://mastodon.example/api/v1/endpoint?max_id=7163058>; rel="next", <https://mastodon.example/api/v1/endpoint?min_id=7275607>; rel="prev". See [RFC 8288](https://www.rfc-editor.org/rfc/rfc8288) for more information.
     */
    public val link: String?
      get() = headers["Link"]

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
  public data class GetNotificationsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetNotificationsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetNotificationsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetNotificationsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNotificationsResponse(),
      OperationResponseUnknownFailure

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

  @Serializable
  public sealed class PostNotificationDismissResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostNotificationDismissResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissResponse(),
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
  public data class PostNotificationDismissResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostNotificationDismissResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostNotificationDismissResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostNotificationDismissResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissResponse(),
      OperationResponseUnknownFailure
}

public fun NotificationsClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsClient = DefaultNotificationsClient(configuration)

public class DefaultNotificationsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsClient {
  override suspend fun getNotifications(
    accountId: String?,
    excludeTypes: List<NotificationTypeEnum>?,
    includeFiltered: Boolean?,
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
    supportedTypes: List<String>?,
    types: List<NotificationTypeEnum>?,
  ): NotificationsClient.GetNotificationsResponse {
    try {
      val response = configuration.client.`get`("api/v1/notifications") {
        url {
          if (accountId != null) {
            parameters.append("account_id", accountId)
          }
          if (excludeTypes != null) {
            parameters.appendAll("exclude_types", excludeTypes.map { it.serialName() })
          }
          if (includeFiltered != null) {
            parameters.append("include_filtered", includeFiltered.toString())
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (minId != null) {
            parameters.append("min_id", minId)
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
          if (supportedTypes != null) {
            parameters.appendAll("supported_types", supportedTypes)
          }
          if (types != null) {
            parameters.appendAll("types", types.map { it.serialName() })
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsClient.GetNotificationsResponseSuccess(response.body<List<Notification>>(), response.headers)
        401, 404, 429, 503 -> NotificationsClient.GetNotificationsResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsClient.GetNotificationsResponseFailure410(response.headers)
        422 -> NotificationsClient.GetNotificationsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsClient.GetNotificationsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.GetNotificationsResponseUnknownFailure(500)
    }
  }

  override suspend fun getNotification(id: String, supportedTypes: List<String>?): NotificationsClient.GetNotificationResponse {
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
        200 -> NotificationsClient.GetNotificationResponseSuccess(response.body<Notification>(), response.headers)
        401, 404, 429, 503 -> NotificationsClient.GetNotificationResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsClient.GetNotificationResponseFailure410(response.headers)
        422 -> NotificationsClient.GetNotificationResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsClient.GetNotificationResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.GetNotificationResponseUnknownFailure(500)
    }
  }

  override suspend fun postNotificationDismiss(id: String): NotificationsClient.PostNotificationDismissResponse {
    try {
      val response = configuration.client.post("api/v1/notifications/{id}/dismiss".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsClient.PostNotificationDismissResponseSuccess(response.headers)
        401, 404, 429, 503 -> NotificationsClient.PostNotificationDismissResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsClient.PostNotificationDismissResponseFailure410(response.headers)
        422 -> NotificationsClient.PostNotificationDismissResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsClient.PostNotificationDismissResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsClient.PostNotificationDismissResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
