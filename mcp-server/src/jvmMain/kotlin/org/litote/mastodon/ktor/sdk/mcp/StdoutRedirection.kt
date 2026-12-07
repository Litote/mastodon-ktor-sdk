package org.litote.mastodon.ktor.sdk.mcp

import java.io.PrintStream

/**
 * Returns the original [System.out], for the MCP messages, and points [System.out] to [System.err]: what the libraries
 * print on [System.out], such as the startup message of kotlin-logging, goes to stderr instead of the MCP stream.
 */
internal fun takeStdout(): PrintStream {
    val mcpOutput = System.out
    System.setOut(System.err)
    return mcpOutput
}
