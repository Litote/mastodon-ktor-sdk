package org.litote.mastodon.ktor.sdk.mcp

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.server.StdioServerTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import kotlinx.coroutines.Job
import kotlinx.io.Sink
import kotlinx.io.Source
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import org.litote.mastodon.ktor.sdk.read.ReadSdk
import org.litote.mastodon.ktor.sdk.send.SendSdk

internal class MastodonMcpServer(
    config: SdkConfiguration,
) {
    private val sendSdk = SendSdk(config)
    private val readSdk = ReadSdk(config)

    private val server =
        Server(
            serverInfo = Implementation(name = "mastodon-mcp-server", version = "1.0"),
            options =
                ServerOptions(
                    capabilities =
                        ServerCapabilities(
                            tools = ServerCapabilities.Tools(listChanged = false),
                        ),
                ),
            instructions = SERVER_INSTRUCTIONS,
        ) {
            addTool(sendTextStatusTool) { request ->
                handleSendTextStatus(request.params.arguments) { sendSdk.sendText(it) }
            }
            addTool(sendMediaStatusTool) { request ->
                handleSendMediaStatus(request.params.arguments) { status, forms -> sendSdk.sendMedia(status, forms) }
            }
            addTool(deleteStatusTool) { request ->
                handleDeleteStatus(request.params.arguments) { sendSdk.deleteStatus(it) }
            }
            addTool(getHomeTimelineTool) { request ->
                handleGetHomeTimeline(request.params.arguments) { readSdk.homeTimeline(it) }
            }
            addTool(getNotificationsTool) { request ->
                handleGetNotifications(request.params.arguments) { readSdk.notifications(it) }
            }
            addTool(searchTool) { request ->
                handleSearch(request.params.arguments) { query, type, limit -> readSdk.search(query, type, limit) }
            }
        }

    /** Names of the registered tools, in registration order. */
    internal val toolNames: List<String> get() = server.tools.keys.toList()

    internal suspend fun start(
        input: Source,
        output: Sink,
    ) {
        val transport = StdioServerTransport(input = input, output = output)
        server.createSession(transport)
        val done = Job()
        server.onClose { done.complete() }
        done.join()
    }
}
