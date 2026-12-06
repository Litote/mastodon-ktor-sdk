package org.litote.mastodon.ktor.sdk.mcp

import kotlinx.cinterop.ExperimentalForeignApi
import platform.posix.STDERR_FILENO
import platform.posix.STDOUT_FILENO
import platform.posix.dup
import platform.posix.dup2

/**
 * Returns a new file descriptor of the original stdout, for the MCP messages, and points stdout to stderr: what the
 * libraries print on stdout, such as kotlin-logging and the Logging plugin of Ktor (println on Kotlin/Native), goes to
 * stderr instead of the MCP stream.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun takeStdout(): Int {
    val mcpOutput = dup(STDOUT_FILENO)
    check(mcpOutput >= 0) { "Cannot duplicate stdout" }
    check(dup2(STDERR_FILENO, STDOUT_FILENO) >= 0) { "Cannot redirect stdout to stderr" }
    return mcpOutput
}
