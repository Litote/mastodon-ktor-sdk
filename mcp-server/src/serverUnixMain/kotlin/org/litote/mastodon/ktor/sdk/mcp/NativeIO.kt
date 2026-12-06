package org.litote.mastodon.ktor.sdk.mcp

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import platform.posix.STDIN_FILENO
import platform.posix.read

@OptIn(ExperimentalForeignApi::class)
internal actual fun nativeStdinSource(): RawSource = PosixStdinSource()

@OptIn(ExperimentalForeignApi::class)
internal actual fun nativeStdoutSink(): RawSink {
    val fd = takeStdout()
    return ChunkedSink { bytes -> bytes.usePinned { platform.posix.write(fd, it.addressOf(0), bytes.size.convert()) } }
}

@OptIn(ExperimentalForeignApi::class)
private class PosixStdinSource : RawSource {
    override fun readAtMostTo(
        sink: Buffer,
        byteCount: Long,
    ): Long {
        val capacity = byteCount.coerceAtMost(8192)
        val bytes = ByteArray(capacity.toInt())
        val bytesRead =
            bytes.usePinned { pinned ->
                read(STDIN_FILENO, pinned.addressOf(0), capacity.convert())
            }
        return if (bytesRead <= 0L) {
            -1L
        } else {
            sink.write(bytes, 0, bytesRead.toInt())
            bytesRead.toLong()
        }
    }

    override fun close() = Unit
}
