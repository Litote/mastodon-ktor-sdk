package org.litote.mastodon.ktor.sdk.mcp

import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import java.io.PrintStream

public suspend fun main() {
    // first: nothing else may write to the MCP output
    val output = takeStdout()
    val config =
        SdkConfiguration(
            server = System.getenv("MASTODON_SERVER") ?: error("MASTODON_SERVER env var not set"),
            token = System.getenv("MASTODON_TOKEN") ?: error("MASTODON_TOKEN env var not set"),
            visibility = System.getenv("MASTODON_VISIBILITY") ?: "unlisted",
            language = System.getenv("MASTODON_LANGUAGE") ?: "en",
            simulate = System.getenv("MASTODON_SIMULATE")?.equals("true", ignoreCase = true) ?: true,
        )
    MastodonMcpServer(config).start(
        input = System.`in`.asSource().buffered(),
        output = output.asSink().buffered(),
    )
}

/**
 * Returns the original [System.out], for the MCP messages, and points [System.out] to [System.err]: what the libraries
 * print on [System.out], such as the startup message of kotlin-logging, goes to stderr instead of the MCP stream.
 */
internal fun takeStdout(): PrintStream {
    val mcpOutput = System.out
    System.setOut(System.err)
    return mcpOutput
}
