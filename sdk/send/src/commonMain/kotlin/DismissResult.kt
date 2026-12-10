package org.litote.mastodon.ktor.sdk.send

import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponse
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.PostNotificationDismissResponseUnknownFailure

/**
 * Sealed result type returned by [SendSdk.dismissNotification].
 */
public sealed class DismissResult {
    /**
     * The notification was dismissed.
     *
     * @property id ID of the dismissed notification.
     */
    public data class Success(
        val id: String,
    ) : DismissResult()

    /**
     * The server refused to dismiss the notification.
     *
     * @property id ID of the notification that could not be dismissed.
     * @property response The raw API response received from the notifications endpoint.
     */
    public data class Failure(
        val id: String,
        val response: PostNotificationDismissResponse,
    ) : DismissResult() {
        /** Human-readable description of the failure, including the server error message when available. */
        public val errorMessage: String
            get() =
                "Failed to dismiss notification $id: " +
                    when (response) {
                        is PostNotificationDismissResponseFailure401 -> response.body.describe()
                        is PostNotificationDismissResponseFailure -> response.body.error
                        is PostNotificationDismissResponseFailure410 -> "HTTP 410"
                        is PostNotificationDismissResponseUnknownFailure -> "HTTP ${response.statusCode}"
                        is PostNotificationDismissResponseSuccess -> "unexpected success response"
                    }
    }

    /**
     * The notification was not dismissed because simulate mode is active.
     *
     * @property id ID of the notification that would have been dismissed.
     */
    public data class Simulated(
        val id: String,
    ) : DismissResult()
}
