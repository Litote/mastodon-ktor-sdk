package org.litote.mastodon.ktor.sdk.read

import org.litote.mastodon.ktor.sdk.api.client.AccountsClient
import org.litote.mastodon.ktor.sdk.api.client.AccountsClient.GetAccountsVerifyCredentialsResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.AccountsClient.GetAccountsVerifyCredentialsResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.AccountsClient.GetAccountsVerifyCredentialsResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.AccountsClient.GetAccountsVerifyCredentialsResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationsResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationsResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationsResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationsResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.NotificationsClient.GetNotificationsResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.SearchClient
import org.litote.mastodon.ktor.sdk.api.client.SearchClient.GetSearchV2ResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.SearchClient.GetSearchV2ResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.SearchClient.GetSearchV2ResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.SearchClient.GetSearchV2ResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.SearchClient.GetSearchV2ResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseFailure
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseFailure401
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseFailure410
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseSuccess
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseSuccess200
import org.litote.mastodon.ktor.sdk.api.client.TimelinesClient.GetTimelineHomeResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.api.model.CredentialAccount
import org.litote.mastodon.ktor.sdk.api.model.Error
import org.litote.mastodon.ktor.sdk.api.model.Notification
import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import org.litote.mastodon.ktor.sdk.api.model.Search
import org.litote.mastodon.ktor.sdk.api.model.Status
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import org.litote.mastodon.ktor.sdk.configuration.toClientConfiguration

/** Maximum number of items that can be requested in a single read call. */
public const val MAX_READ_LIMIT: Int = 40

/** Number of items returned when no limit is given. */
public const val DEFAULT_READ_LIMIT: Int = 20

private const val HTTP_GONE = "HTTP 410"

/** Kind of results a [ReadSdk.search] is restricted to. */
public enum class SearchType(
    internal val apiValue: String,
) {
    ACCOUNTS("accounts"),
    STATUSES("statuses"),
    HASHTAGS("hashtags"),
}

/**
 * Filter of a [ReadSdk.notifications] call. Every property left `null` (or empty) does not filter.
 *
 * Polling the new notifications of a kind, e.g. the mentions received by a bot, is done with [sinceId] set to the
 * most recent notification already handled:
 *
 * ```kotlin
 * reader.notifications(NotificationFilter(sinceId = lastId, types = setOf(NotificationTypeEnum.MENTION)))
 * ```
 *
 * @property sinceId Returns only notifications more recent than this notification ID.
 * @property maxId Returns only notifications older than this notification ID.
 * @property types Returns only notifications of these types.
 * @property excludeTypes Leaves out notifications of these types.
 */
public data class NotificationFilter(
    val sinceId: String? = null,
    val maxId: String? = null,
    val types: Set<NotificationTypeEnum> = emptySet(),
    val excludeTypes: Set<NotificationTypeEnum> = emptySet(),
)

/**
 * Sealed result type returned by [ReadSdk] operations.
 */
public sealed class ReadResult<out T> {
    /**
     * The read request succeeded.
     *
     * @property value The data returned by the server.
     */
    public data class Success<out T>(
        val value: T,
    ) : ReadResult<T>()

    /**
     * The read request failed.
     *
     * @property errorMessage Human-readable description of the failure, including the server error message when available.
     */
    public data class Failure(
        val errorMessage: String,
    ) : ReadResult<Nothing>()
}

/**
 * High-level SDK for reading data from a Mastodon instance: home timeline, notifications and search.
 *
 * Read operations always contact the server, even when [SdkConfiguration.simulate] is `true`,
 * since they have no side effect.
 *
 * ```kotlin
 * val sdk = ReadSdk(SdkConfiguration(server = "mastodon.social", token = "…"))
 * when (val result = sdk.homeTimeline(limit = 10)) {
 *     is ReadResult.Success -> result.value.forEach { println(it.content) }
 *     is ReadResult.Failure -> println(result.errorMessage)
 * }
 * ```
 *
 * @param clientConfig Low-level configuration used by the generated API clients.
 */
public class ReadSdk public constructor(
    private val clientConfig: ClientConfiguration,
) {
    /** Creates a [ReadSdk] configured from the given [SdkConfiguration]. */
    public constructor(config: SdkConfiguration) : this(config.toClientConfiguration())

    /**
     * Returns the most recent statuses of the authenticated user's home timeline.
     *
     * @param limit Number of statuses to return, between 1 and [MAX_READ_LIMIT].
     * @throws IllegalArgumentException if [limit] is out of range.
     */
    public suspend fun homeTimeline(limit: Int = DEFAULT_READ_LIMIT): ReadResult<List<Status>> {
        requireLimit(limit)
        val prefix = "Failed to read home timeline"
        return when (val response = TimelinesClient(clientConfig).getTimelineHome(limit = limit.toLong())) {
            is GetTimelineHomeResponseSuccess200 -> ReadResult.Success(response.body)
            is GetTimelineHomeResponseSuccess -> failure(prefix, "timeline is being regenerated, try again later")
            is GetTimelineHomeResponseFailure401 -> failure(prefix, response.body.describe())
            is GetTimelineHomeResponseFailure -> failure(prefix, response.body.error)
            is GetTimelineHomeResponseFailure410 -> failure(prefix, HTTP_GONE)
            is GetTimelineHomeResponseUnknownFailure -> failure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /**
     * Returns the most recent notifications of the authenticated user.
     *
     * @param limit Number of notifications to return, between 1 and [MAX_READ_LIMIT].
     * @throws IllegalArgumentException if [limit] is out of range.
     */
    public suspend fun notifications(limit: Int = DEFAULT_READ_LIMIT): ReadResult<List<Notification>> =
        notifications(NotificationFilter(), limit)

    /**
     * Returns the most recent notifications of the authenticated user that match [filter].
     *
     * @param filter Notifications to return (types, range of IDs).
     * @param limit Number of notifications to return, between 1 and [MAX_READ_LIMIT].
     * @throws IllegalArgumentException if [limit] is out of range.
     */
    public suspend fun notifications(
        filter: NotificationFilter,
        limit: Int = DEFAULT_READ_LIMIT,
    ): ReadResult<List<Notification>> {
        requireLimit(limit)
        val prefix = "Failed to read notifications"
        val response =
            NotificationsClient(clientConfig).getNotifications(
                limit = limit.toLong(),
                sinceId = filter.sinceId,
                maxId = filter.maxId,
                types = filter.types.takeIf { it.isNotEmpty() }?.toList(),
                excludeTypes = filter.excludeTypes.takeIf { it.isNotEmpty() }?.toList(),
            )
        return when (response) {
            is GetNotificationsResponseSuccess -> ReadResult.Success(response.body)
            is GetNotificationsResponseFailure401 -> failure(prefix, response.body.describe())
            is GetNotificationsResponseFailure -> failure(prefix, response.body.error)
            is GetNotificationsResponseFailure410 -> failure(prefix, HTTP_GONE)
            is GetNotificationsResponseUnknownFailure -> failure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /**
     * Returns a single notification of the authenticated user, e.g. the one a Web Push message refers to.
     *
     * @param id ID of the notification. Must not be blank.
     * @throws IllegalArgumentException if [id] is blank.
     */
    public suspend fun notification(id: String): ReadResult<Notification> {
        require(id.isNotBlank()) { "Notification id is required" }
        val prefix = "Failed to read notification $id"
        return when (val response = NotificationsClient(clientConfig).getNotification(id)) {
            is GetNotificationResponseSuccess -> ReadResult.Success(response.body)
            is GetNotificationResponseFailure401 -> failure(prefix, response.body.describe())
            is GetNotificationResponseFailure -> failure(prefix, response.body.error)
            is GetNotificationResponseFailure410 -> failure(prefix, HTTP_GONE)
            is GetNotificationResponseUnknownFailure -> failure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /**
     * Returns the account the token belongs to, e.g. to recognize its own mentions and statuses.
     */
    public suspend fun verifyCredentials(): ReadResult<CredentialAccount> {
        val prefix = "Failed to verify credentials"
        return when (val response = AccountsClient(clientConfig).getAccountsVerifyCredentials()) {
            is GetAccountsVerifyCredentialsResponseSuccess -> ReadResult.Success(response.body)
            is GetAccountsVerifyCredentialsResponseFailure401 -> failure(prefix, response.body.describe())
            is GetAccountsVerifyCredentialsResponseFailure -> failure(prefix, HTTP_GONE)
            is GetAccountsVerifyCredentialsResponseUnknownFailure -> failure(prefix, "HTTP ${response.statusCode}")
        }
    }

    /**
     * Searches accounts, statuses and hashtags.
     *
     * @param query Text to search for. Must not be blank.
     * @param type Restricts results to a single kind, or `null` for all kinds.
     * @param limit Maximum number of results per kind, between 1 and [MAX_READ_LIMIT].
     * @throws IllegalArgumentException if [query] is blank or [limit] is out of range.
     */
    public suspend fun search(
        query: String,
        type: SearchType? = null,
        limit: Int = DEFAULT_READ_LIMIT,
    ): ReadResult<Search> {
        require(query.isNotBlank()) { "Search query is required" }
        requireLimit(limit)
        val prefix = "Failed to search"
        val response =
            SearchClient(clientConfig).getSearchV2(
                q = query,
                limit = limit.toLong(),
                type = type?.apiValue,
            )
        return when (response) {
            is GetSearchV2ResponseSuccess -> ReadResult.Success(response.body)
            is GetSearchV2ResponseFailure401 -> failure(prefix, response.body.describe())
            is GetSearchV2ResponseFailure -> failure(prefix, response.body.error)
            is GetSearchV2ResponseFailure410 -> failure(prefix, HTTP_GONE)
            is GetSearchV2ResponseUnknownFailure -> failure(prefix, "HTTP ${response.statusCode}")
        }
    }
}

private fun requireLimit(limit: Int) {
    require(limit in 1..MAX_READ_LIMIT) { "Limit must be between 1 and $MAX_READ_LIMIT" }
}

private fun failure(
    prefix: String,
    detail: String,
): ReadResult.Failure = ReadResult.Failure("$prefix: $detail")

internal fun Error.describe(): String = errorDescription?.let { "$error ($it)" } ?: error
