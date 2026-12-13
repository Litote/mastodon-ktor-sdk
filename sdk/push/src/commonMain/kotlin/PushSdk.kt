package org.litote.mastodon.ktor.sdk.push

import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.api.client.PushClient
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionRequest
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.PushClient.CreatePushSubscriptionResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.DeletePushSubscriptionResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.DeletePushSubscriptionResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.PushClient.DeletePushSubscriptionResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.PushClient.DeletePushSubscriptionResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.PushClient.DeletePushSubscriptionResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.GetPushSubscriptionResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.GetPushSubscriptionResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.PushClient.GetPushSubscriptionResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.PushClient.GetPushSubscriptionResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.PushClient.GetPushSubscriptionResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionRequest
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.PushClient.PutPushSubscriptionResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.model.Error
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.api.model.WebPushSubscription
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import org.litote.mastodon.ktor.sdk.configuration.toClientConfiguration
import org.litote.mastodon.ktor.sdk.read.ReadResult
import org.litote.mastodon.ktor.sdk.read.ReadSdk

/**
 * Public keys of a Web Push subscription, given to the server so that it encrypts the push messages for their owner.
 *
 * `WebPushKeys.generate()` creates the key pair and `WebPushKeys.publicKeys` returns this object.
 *
 * @property p256dh Base64url-encoded public key of an ECDH key pair on the P-256 curve (uncompressed point).
 * @property auth Base64url-encoded authentication secret of 16 random bytes.
 */
public data class PushKeys(
    val p256dh: String,
    val auth: String,
)

/** Accounts whose notifications are pushed. */
public enum class PushPolicy(
    internal val apiValue: String,
) {
    /** Notifications from everybody. */
    ALL("all"),

    /** Notifications from the accounts the user follows. */
    FOLLOWED("followed"),

    /** Notifications from the accounts that follow the user. */
    FOLLOWER("follower"),

    /** No notification. */
    NONE("none"),
}

/**
 * High-level SDK for the Web Push subscription of the authenticated token: the server then sends an encrypted
 * HTTP request to an endpoint for each notification, instead of being polled.
 *
 * A token has at most one subscription: subscribing again replaces it. The token needs the `push` scope.
 * Decrypting the push messages is done by `WebPushDecryptor`.
 *
 * ```kotlin
 * val keys = WebPushKeys.generate() // keep them: they decrypt the messages
 * PushSdk(config).subscribe("https://bot.example.com/push", keys.publicKeys, setOf(NotificationTypeEnum.MENTION))
 * ```
 *
 * Like [ReadSdk], it always contacts the server, even when [SdkConfiguration.simulate] is `true`.
 *
 * @param clientConfig Low-level configuration used by the generated API clients.
 */
public class PushSdk public constructor(
    private val clientConfig: ClientConfiguration,
) {
    /** Creates a [PushSdk] configured from the given [SdkConfiguration]. */
    public constructor(config: SdkConfiguration) : this(config.toClientConfiguration())

    /**
     * Subscribes the token to Web Push, replacing its current subscription if any.
     *
     * @param endpoint HTTPS URL the server sends the push messages to.
     * @param keys Public keys the push messages are encrypted for.
     * @param alerts Types of notifications to push. Types the API cannot push are ignored.
     * @param policy Accounts whose notifications are pushed.
     * @param standard `true` for the standard Web Push encryption (RFC 8291, `aes128gcm`, Mastodon 4.4 and later),
     *   `false` for the legacy draft (`aesgcm`), which `WebPushDecryptor` does not decrypt.
     * @throws IllegalArgumentException if [endpoint] is not an HTTPS URL.
     */
    public suspend fun subscribe(
        endpoint: String,
        keys: PushKeys,
        alerts: Set<NotificationTypeEnum>,
        policy: PushPolicy = PushPolicy.ALL,
        standard: Boolean = true,
    ): ReadResult<WebPushSubscription> {
        require(endpoint.startsWith("https://")) { "Push endpoint must be an HTTPS URL" }
        val request =
            CreatePushSubscriptionRequest(
                subscription =
                    CreatePushSubscriptionRequest.Subscription(
                        endpoint = endpoint,
                        keys = CreatePushSubscriptionRequest.Subscription.Keys(auth = keys.auth, p256dh = keys.p256dh),
                        standard = standard,
                    ),
                data = CreatePushSubscriptionRequest.Data(alerts = alerts.toCreateAlerts(), policy = policy.apiValue),
            )
        val prefix = "Failed to subscribe to push notifications"
        return when (val response = PushClient(clientConfig).createPushSubscription(request)) {
            is CreatePushSubscriptionResponseSuccess -> ReadResult.Success(response.body)
            is CreatePushSubscriptionResponseFailure401 -> pushFailure(prefix, response.body.describe())
            is CreatePushSubscriptionResponseFailure -> pushFailure(prefix, response.body.error)
            is CreatePushSubscriptionResponseFailure410 -> pushFailure(prefix, PUSH_HTTP_GONE)
            is CreatePushSubscriptionResponseUnknownFailure -> pushFailure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /** Returns the current Web Push subscription of the token. */
    public suspend fun subscription(): ReadResult<WebPushSubscription> {
        val prefix = "Failed to read push subscription"
        return when (val response = PushClient(clientConfig).getPushSubscription()) {
            is GetPushSubscriptionResponseSuccess -> ReadResult.Success(response.body)
            is GetPushSubscriptionResponseFailure401 -> pushFailure(prefix, response.body.describe())
            is GetPushSubscriptionResponseFailure -> pushFailure(prefix, response.body.error)
            is GetPushSubscriptionResponseFailure410 -> pushFailure(prefix, PUSH_HTTP_GONE)
            is GetPushSubscriptionResponseUnknownFailure -> pushFailure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /**
     * Changes the notifications pushed by the current subscription, keeping its endpoint and keys.
     *
     * @param alerts Types of notifications to push. Types the API cannot push are ignored.
     * @param policy Accounts whose notifications are pushed.
     */
    public suspend fun update(
        alerts: Set<NotificationTypeEnum>,
        policy: PushPolicy = PushPolicy.ALL,
    ): ReadResult<WebPushSubscription> {
        val request =
            PutPushSubscriptionRequest(
                data = PutPushSubscriptionRequest.Data(alerts = alerts.toPutAlerts()),
                policy = policy.apiValue,
            )
        val prefix = "Failed to update push subscription"
        return when (val response = PushClient(clientConfig).putPushSubscription(request)) {
            is PutPushSubscriptionResponseSuccess -> ReadResult.Success(response.body)
            is PutPushSubscriptionResponseFailure401 -> pushFailure(prefix, response.body.describe())
            is PutPushSubscriptionResponseFailure -> pushFailure(prefix, response.body.error)
            is PutPushSubscriptionResponseFailure410 -> pushFailure(prefix, PUSH_HTTP_GONE)
            is PutPushSubscriptionResponseUnknownFailure -> pushFailure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /** Removes the Web Push subscription of the token. */
    public suspend fun unsubscribe(): ReadResult<Unit> {
        val prefix = "Failed to remove push subscription"
        return when (val response = PushClient(clientConfig).deletePushSubscription()) {
            is DeletePushSubscriptionResponseSuccess -> ReadResult.Success(Unit)
            is DeletePushSubscriptionResponseFailure401 -> pushFailure(prefix, response.body.describe())
            is DeletePushSubscriptionResponseFailure -> pushFailure(prefix, response.body.error)
            is DeletePushSubscriptionResponseFailure410 -> pushFailure(prefix, PUSH_HTTP_GONE)
            is DeletePushSubscriptionResponseUnknownFailure -> pushFailure(prefix, "HTTP ${response.statusCode}")
        }
    }
}

private const val PUSH_HTTP_GONE = "HTTP 410"

private fun pushFailure(
    prefix: String,
    detail: String,
): ReadResult.Failure = ReadResult.Failure("$prefix: $detail")

private fun Set<NotificationTypeEnum>.alert(type: NotificationTypeEnum): Boolean = type in this

private fun Set<NotificationTypeEnum>.toCreateAlerts(): CreatePushSubscriptionRequest.Data.Alerts =
    CreatePushSubscriptionRequest.Data.Alerts(
        adminReport = alert(NotificationTypeEnum.ADMIN_REPORT),
        adminSignUp = alert(NotificationTypeEnum.ADMIN_SIGN_UP),
        favourite = alert(NotificationTypeEnum.FAVOURITE),
        follow = alert(NotificationTypeEnum.FOLLOW),
        followRequest = alert(NotificationTypeEnum.FOLLOW_REQUEST),
        mention = alert(NotificationTypeEnum.MENTION),
        poll = alert(NotificationTypeEnum.POLL),
        quote = alert(NotificationTypeEnum.QUOTE),
        quotedUpdate = alert(NotificationTypeEnum.QUOTED_UPDATE),
        reblog = alert(NotificationTypeEnum.REBLOG),
        status = alert(NotificationTypeEnum.STATUS),
        update = alert(NotificationTypeEnum.UPDATE),
    )

private fun Set<NotificationTypeEnum>.toPutAlerts(): PutPushSubscriptionRequest.Data.Alerts =
    PutPushSubscriptionRequest.Data.Alerts(
        adminReport = alert(NotificationTypeEnum.ADMIN_REPORT),
        adminSignUp = alert(NotificationTypeEnum.ADMIN_SIGN_UP),
        favourite = alert(NotificationTypeEnum.FAVOURITE),
        follow = alert(NotificationTypeEnum.FOLLOW),
        followRequest = alert(NotificationTypeEnum.FOLLOW_REQUEST),
        mention = alert(NotificationTypeEnum.MENTION),
        poll = alert(NotificationTypeEnum.POLL),
        reblog = alert(NotificationTypeEnum.REBLOG),
        status = alert(NotificationTypeEnum.STATUS),
        update = alert(NotificationTypeEnum.UPDATE),
    )

private fun Error.describe(): String = errorDescription?.let { "$error ($it)" } ?: error
