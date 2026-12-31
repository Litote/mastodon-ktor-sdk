package org.litote.mastodon.ktor.sdk.notificationsApiV2NotificationsPolicyPatch.client

import io.ktor.client.call.body
import io.ktor.client.request.patch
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
import org.litote.mastodon.ktor.sdk.sharedNotificationsapiv2notificationspolicyget8e1c5c6c.model.NotificationPolicy

public interface NotificationsApiV2NotificationsPolicyPatchClient {
  /**
   * Update the filtering policy for notifications
   */
  public suspend fun patchNotificationPolicyV2(): PatchNotificationPolicyV2Response

  @Serializable
  public sealed class PatchNotificationPolicyV2Response : OperationResponse<NotificationPolicy> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PatchNotificationPolicyV2ResponseSuccess(
    override val body: NotificationPolicy,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchNotificationPolicyV2Response(),
      OperationResponseSuccess<NotificationPolicy> {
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
  public data class PatchNotificationPolicyV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchNotificationPolicyV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PatchNotificationPolicyV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchNotificationPolicyV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PatchNotificationPolicyV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchNotificationPolicyV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PatchNotificationPolicyV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchNotificationPolicyV2Response(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV2NotificationsPolicyPatchClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV2NotificationsPolicyPatchClient = DefaultNotificationsApiV2NotificationsPolicyPatchClient(configuration)

public class DefaultNotificationsApiV2NotificationsPolicyPatchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV2NotificationsPolicyPatchClient {
  override suspend fun patchNotificationPolicyV2(): NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2Response {
    try {
      val response = configuration.client.patch("api/v2/notifications/policy") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseSuccess(response.body<NotificationPolicy>(), response.headers)
        401, 404, 429, 503 -> NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseFailure410(response.headers)
        422 -> NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV2NotificationsPolicyPatchClient.PatchNotificationPolicyV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
