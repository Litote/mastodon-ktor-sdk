package org.litote.mastodon.ktor.sdk.mcp

import io.modelcontextprotocol.kotlin.sdk.types.Tool
import io.modelcontextprotocol.kotlin.sdk.types.ToolAnnotations
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import org.litote.mastodon.ktor.sdk.read.DEFAULT_READ_LIMIT
import org.litote.mastodon.ktor.sdk.read.MAX_READ_LIMIT

internal const val TOOL_SEND_TEXT_STATUS = "send_text_status"
internal const val TOOL_SEND_MEDIA_STATUS = "send_media_status"
internal const val TOOL_DELETE_STATUS = "delete_status"
internal const val TOOL_GET_HOME_TIMELINE = "get_home_timeline"
internal const val TOOL_GET_NOTIFICATIONS = "get_notifications"
internal const val TOOL_SEARCH = "search"

/** Instructions sent to the client at initialization, describing the server as a whole. */
internal const val SERVER_INSTRUCTIONS =
    "Reads and publishes on one Mastodon account, the one of the configured access token. " +
        "Read tools ($TOOL_GET_HOME_TIMELINE, $TOOL_GET_NOTIFICATIONS, $TOOL_SEARCH) return plain text where each status " +
        "ends with its URL and '(id: ...)': pass that id as in_reply_to_id to reply, or to $TOOL_DELETE_STATUS. " +
        "Write tools ($TOOL_SEND_TEXT_STATUS, $TOOL_SEND_MEDIA_STATUS, $TOOL_DELETE_STATUS) act immediately " +
        "on the account and are seen by others: confirm the content with the user first. When MASTODON_SIMULATE=true, write tools only " +
        "describe what they would do ('[simulate] ...' lines) and change nothing."

private const val SIMULATE_NOTE =
    "When the server runs in simulate mode (MASTODON_SIMULATE=true), nothing is sent and the call returns " +
        "'[simulate] ...' lines describing the request instead."

private const val POSTED_NOTE =
    "On success, returns 'Status posted: <url>'; the status id is the last segment of that URL. " +
        "On failure, returns an error with the server message (e.g. invalid token, text too long). " +
        "Not idempotent: each call publishes a new status."

private const val STATUS_BLOCK_NOTE =
    "Each status is rendered as '@author · creation date' (followed by '(boosted by @account)' for a boost), " +
        "then its text converted from HTML (prefixed by '[CW: ...]' when it has a content warning), " +
        "then its URL and '(id: ...)'."

/** Behaviour hints of a tool, see [ToolAnnotations]. */
private enum class ToolKind(
    val readOnly: Boolean,
    val destructive: Boolean,
    val idempotent: Boolean,
) {
    READ(readOnly = true, destructive = false, idempotent = true),
    PUBLISH(readOnly = false, destructive = false, idempotent = false),
    DELETE(readOnly = false, destructive = true, idempotent = true),
}

internal val sendTextStatusTool: Tool =
    tool(
        name = TOOL_SEND_TEXT_STATUS,
        title = "Post a text status",
        kind = ToolKind.PUBLISH,
        description =
            "Publish a new text-only status (toot) on the authenticated Mastodon account. " +
                "Use $TOOL_SEND_MEDIA_STATUS instead to attach images or videos, and set in_reply_to_id to reply " +
                "to an existing status. $POSTED_NOTE $SIMULATE_NOTE",
        schema =
            ToolSchema(
                properties =
                    buildJsonObject {
                        stringProperty(
                            ARG_TEXT,
                            "Body of the status, in plain text. Mentions (@user@instance), #hashtags and URLs are " +
                                "linked by the server. Must not be blank; the maximum length is set by the instance " +
                                "(500 characters on most).",
                        )
                        statusOptions()
                    },
                required = listOf(ARG_TEXT),
            ),
    )

internal val sendMediaStatusTool: Tool =
    tool(
        name = TOOL_SEND_MEDIA_STATUS,
        title = "Post a status with media",
        kind = ToolKind.PUBLISH,
        description =
            "Upload 1 to $MAX_ATTACHMENTS local image or video files and publish them in a new status on the " +
                "authenticated Mastodon account. Use $TOOL_SEND_TEXT_STATUS for a status without attachments. " +
                "The files are uploaded first, then the call waits up to 60 seconds for the server to process them; " +
                "if a file is missing, an upload fails or processing does not finish in time, an error is returned " +
                "and no status is published. $POSTED_NOTE $SIMULATE_NOTE",
        schema =
            ToolSchema(
                properties =
                    buildJsonObject {
                        putJsonObject(ARG_FILES) {
                            put("type", "array")
                            putJsonObject("items") { put("type", "string") }
                            put("minItems", 1)
                            put("maxItems", MAX_ATTACHMENTS)
                            put(
                                "description",
                                "Absolute paths of the local files to attach, readable by the MCP server process. " +
                                    "Supported extensions: jpg, jpeg, png, gif, webp (images), mp4, mov (videos).",
                            )
                        }
                        putJsonObject(ARG_DESCRIPTIONS) {
                            put("type", "array")
                            putJsonObject("items") { put("type", "string") }
                            put("maxItems", MAX_ATTACHMENTS)
                            put(
                                "description",
                                "Alt text describing each attachment for screen readers, matched by position with " +
                                    "'$ARG_FILES' (first description for the first file). Strongly recommended. " +
                                    "A missing or blank entry leaves that attachment without alt text.",
                            )
                        }
                        stringProperty(
                            ARG_TEXT,
                            "Optional body of the status, in plain text. Mentions, #hashtags and URLs are linked " +
                                "by the server. Omit to post the attachments alone.",
                        )
                        statusOptions()
                    },
                required = listOf(ARG_FILES),
            ),
    )

internal val deleteStatusTool: Tool =
    tool(
        name = TOOL_DELETE_STATUS,
        title = "Delete a status",
        kind = ToolKind.DELETE,
        description =
            "Permanently delete a status published by the authenticated Mastodon account, e.g. to remove a post " +
                "made by mistake. This cannot be undone: the status, its favourites and its boosts are removed, " +
                "and replies to it lose their parent. Statuses of other accounts cannot be deleted. " +
                "On success, returns 'Status <id> deleted'; if the status does not exist or belongs to another " +
                "account, returns an error with the server message. $SIMULATE_NOTE",
        schema =
            ToolSchema(
                properties =
                    buildJsonObject {
                        stringProperty(
                            ARG_ID,
                            "ID of the status to delete (e.g. '109876543210987654', not its URL): the '(id: ...)' " +
                                "shown by $TOOL_GET_HOME_TIMELINE, $TOOL_GET_NOTIFICATIONS or $TOOL_SEARCH, or the last " +
                                "segment of the URL returned by $TOOL_SEND_TEXT_STATUS and $TOOL_SEND_MEDIA_STATUS.",
                        )
                    },
                required = listOf(ARG_ID),
            ),
    )

internal val getHomeTimelineTool: Tool =
    tool(
        name = TOOL_GET_HOME_TIMELINE,
        title = "Read the home timeline",
        kind = ToolKind.READ,
        description =
            "Read the latest statuses of the authenticated account's home timeline (posts and boosts from followed " +
                "accounts and hashtags), newest first. Use $TOOL_GET_NOTIFICATIONS for mentions, favourites, boosts " +
                "and follows addressed to the account, and $TOOL_SEARCH for content outside the timeline. " +
                "$STATUS_BLOCK_NOTE Statuses are separated by a blank line; returns 'No statuses.' when the " +
                "timeline is empty. Returns an error if the token is invalid, or while the server is still " +
                "rebuilding the timeline after a long inactivity (retry a few seconds later). " +
                "Read-only, also in simulate mode.",
        schema = ToolSchema(properties = buildJsonObject { limitProperty("statuses") }),
    )

internal val getNotificationsTool: Tool =
    tool(
        name = TOOL_GET_NOTIFICATIONS,
        title = "Read notifications",
        kind = ToolKind.READ,
        description =
            "Read the latest notifications of the authenticated Mastodon account, newest first: mentions and " +
                "replies, favourites, boosts, new followers and follow requests, poll results, edits of boosted " +
                "statuses. Use $TOOL_GET_HOME_TIMELINE for the posts of followed accounts. Each notification is " +
                "rendered as '<type> from @account · date' (type is e.g. mention, favourite, reblog, follow), " +
                "followed, when it relates to a status, by that status text, URL and '(id: ...)' — reply to a " +
                "mention with $TOOL_SEND_TEXT_STATUS and that id as in_reply_to_id. Notifications are separated by " +
                "a blank line; returns 'No notifications.' when there are none. Does not mark notifications as read. " +
                "Read-only, also in simulate mode.",
        schema = ToolSchema(properties = buildJsonObject { limitProperty("notifications") }),
    )

internal val searchTool: Tool =
    tool(
        name = TOOL_SEARCH,
        title = "Search Mastodon",
        kind = ToolKind.READ,
        description =
            "Search accounts, statuses and hashtags from the authenticated account's Mastodon instance, e.g. to " +
                "find a user's handle, a hashtag or a status to reply to. Use $TOOL_GET_HOME_TIMELINE to read " +
                "recent posts of followed accounts instead. Results are grouped under 'Accounts:' " +
                "('- @handle (display name) url'), 'Statuses:' (same blocks as $TOOL_GET_HOME_TIMELINE, with " +
                "'(id: ...)') and 'Hashtags:' ('- #name url'); empty groups are left out and 'No results.' is " +
                "returned when nothing matches. Full-text status search depends on the instance configuration and " +
                "may return few statuses. Read-only, also in simulate mode.",
        schema =
            ToolSchema(
                properties =
                    buildJsonObject {
                        stringProperty(
                            ARG_QUERY,
                            "Text to search for: keywords, an account handle (e.g. 'user' or '@user@instance'), " +
                                "a hashtag (e.g. '#kotlin') or the URL of a status or account. Must not be blank.",
                        )
                        putJsonObject(ARG_TYPE) {
                            put("type", "string")
                            putJsonArray("enum") {
                                add("accounts")
                                add("statuses")
                                add("hashtags")
                            }
                            put("description", "Restrict results to one kind. Omit to search all three kinds.")
                        }
                        limitProperty("results per kind")
                    },
                required = listOf(ARG_QUERY),
            ),
    )

/** All the tools exposed by the server, in registration order. */
internal val mastodonTools: List<Tool> =
    listOf(
        sendTextStatusTool,
        sendMediaStatusTool,
        deleteStatusTool,
        getHomeTimelineTool,
        getNotificationsTool,
        searchTool,
    )

private fun tool(
    name: String,
    title: String,
    kind: ToolKind,
    description: String,
    schema: ToolSchema,
): Tool =
    Tool(
        name = name,
        title = title,
        description = description,
        inputSchema = schema,
        annotations =
            ToolAnnotations(
                title = title,
                readOnlyHint = kind.readOnly,
                destructiveHint = kind.destructive,
                idempotentHint = kind.idempotent,
                openWorldHint = true,
            ),
    )

private fun JsonObjectBuilder.stringProperty(
    name: String,
    description: String,
) {
    putJsonObject(name) {
        put("type", "string")
        put("description", description)
    }
}

private fun JsonObjectBuilder.limitProperty(items: String) {
    putJsonObject(ARG_LIMIT) {
        put("type", "integer")
        put("minimum", 1)
        put("maximum", MAX_READ_LIMIT)
        put("default", DEFAULT_READ_LIMIT)
        put(
            "description",
            "Maximum number of $items to return, from 1 to $MAX_READ_LIMIT (default $DEFAULT_READ_LIMIT). " +
                "Values out of range are clamped.",
        )
    }
}

private fun JsonObjectBuilder.statusOptions() {
    putJsonObject(ARG_VISIBILITY) {
        put("type", "string")
        putJsonArray("enum") {
            add("public")
            add("unlisted")
            add("private")
            add("direct")
        }
        put(
            "description",
            "Who can see the status: public (everyone, listed in public timelines), unlisted (everyone, not listed " +
                "in public timelines), private (followers only), direct (mentioned accounts only). Omit to use " +
                "MASTODON_VISIBILITY if set, otherwise the account's default visibility.",
        )
    }
    stringProperty(
        ARG_LANGUAGE,
        "ISO 639-1 two-letter language code of the status (e.g. 'en', 'fr'). Omit to use MASTODON_LANGUAGE if set, " +
            "otherwise the server chooses.",
    )
    stringProperty(
        ARG_SPOILER_TEXT,
        "Content warning shown instead of the body until the reader expands it (e.g. 'spoilers'). " +
            "Omit for no content warning.",
    )
    stringProperty(
        ARG_IN_REPLY_TO_ID,
        "ID of the status to reply to: the '(id: ...)' shown by $TOOL_GET_HOME_TIMELINE, $TOOL_GET_NOTIFICATIONS or " +
            "$TOOL_SEARCH. Omit for a new top-level status.",
    )
}
