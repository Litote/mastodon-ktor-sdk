package org.litote.mastodon.ktor.sdk.mcp

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.readByteArray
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

/**
 * Sink of the MCP messages: gives the bytes by chunks of at most 8 KiB to [writeChunk], the write() of the platform
 * (its size and result types differ between Unix and Windows).
 */
internal class ChunkedSink(
    private val writeChunk: (ByteArray) -> Unit,
) : RawSink {
    override fun write(
        source: Buffer,
        byteCount: Long,
    ) {
        var remaining = byteCount
        while (remaining > 0L) {
            val chunk = remaining.coerceAtMost(8192)
            writeChunk(source.readByteArray(chunk.toInt()))
            remaining -= chunk
        }
    }

    override fun flush() = Unit

    override fun close() = Unit
}
