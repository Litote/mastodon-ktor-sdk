package org.litote.mastodon.ktor.sdk.notificationsApiV2NotificationsGroupKeyDismissPost.client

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

public interface NotificationsApiV2NotificationsGroupKeyDismissPostClient {
  /**
   * Dismiss a single notification group
   */
  public suspend fun postNotificationDismissV2(groupKey: String): PostNotificationDismissV2Response

  @Serializable
  public sealed class PostNotificationDismissV2Response : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostNotificationDismissV2ResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissV2Response(),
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
  public data class PostNotificationDismissV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostNotificationDismissV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostNotificationDismissV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostNotificationDismissV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostNotificationDismissV2Response(),
      OperationResponseUnknownFailure
}

public fun NotificationsApiV2NotificationsGroupKeyDismissPostClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsApiV2NotificationsGroupKeyDismissPostClient = DefaultNotificationsApiV2NotificationsGroupKeyDismissPostClient(configuration)

public class DefaultNotificationsApiV2NotificationsGroupKeyDismissPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsApiV2NotificationsGroupKeyDismissPostClient {
  override suspend fun postNotificationDismissV2(groupKey: String): NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2Response {
    try {
      val response = configuration.client.post("api/v2/notifications/{group_key}/dismiss".replace("/{group_key}", "/${groupKey.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseSuccess(response.headers)
        401, 404, 429, 503 -> NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseFailure410(response.headers)
        422 -> NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return NotificationsApiV2NotificationsGroupKeyDismissPostClient.PostNotificationDismissV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
