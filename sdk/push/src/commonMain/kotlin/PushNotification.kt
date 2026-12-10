package org.litote.mastodon.ktor.sdk.push

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.read.ReadSdk

/**
 * Decrypted content of a Web Push message sent by Mastodon.
 *
 * It only identifies the notification: read it with [ReadSdk.notification] to get the status and the account.
 * The access token that Mastodon also puts in the message is left out, so that it is not logged by mistake.
 *
 * @property notificationId ID of the notification.
 * @property notificationType Type of the notification, [NotificationTypeEnum.UNKNOWN_] if not known by this SDK.
 * @property preferredLocale Locale of the user the notification is for, if given.
 * @property title Title of the notification, as shown by a browser.
 * @property body Text of the notification, as shown by a browser.
 */
public data class PushNotification(
    val notificationId: String,
    val notificationType: NotificationTypeEnum,
    val preferredLocale: String?,
    val title: String?,
    val body: String?,
) {
    public companion object {
        /**
         * Parses the decrypted JSON payload of a Mastodon push message.
         *
         * @throws IllegalArgumentException if [json] is not a JSON object with a `notification_id`.
         */
        public fun parse(json: String): PushNotification {
            val payload =
                try {
                    Json.parseToJsonElement(json) as? JsonObject
                } catch (e: SerializationException) {
                    throw IllegalArgumentException("Push payload is not JSON", e)
                }
            requireNotNull(payload) { "Push payload is not a JSON object" }
            val id = payload.string("notification_id")
            require(!id.isNullOrBlank()) { "Push payload has no notification_id" }
            val type = payload.string("notification_type")
            return PushNotification(
                notificationId = id,
                notificationType =
                    NotificationTypeEnum.entries.firstOrNull { it != NotificationTypeEnum.UNKNOWN_ && it.serialName() == type }
                        ?: NotificationTypeEnum.UNKNOWN_,
                preferredLocale = payload.string("preferred_locale"),
                title = payload.string("title"),
                body = payload.string("body"),
            )
        }
    }
}

/** Value of a string or number field: Mastodon sends `notification_id` as a number. */
private fun JsonObject.string(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
