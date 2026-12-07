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
import platform.windows.GetStdHandle
import platform.windows.STD_ERROR_HANDLE
import platform.windows.STD_OUTPUT_HANDLE
import platform.windows.SetStdHandle

// On Windows, _read()/_write() return Int (32-bit), unlike Unix where ssize_t is 64-bit.
// Each platform has its own actual implementation to avoid the bit-width mismatch in
// the shared serverNativeMain intermediate source set.

@OptIn(ExperimentalForeignApi::class)
internal actual fun nativeStdinSource(): RawSource = WindowsStdinSource()

@OptIn(ExperimentalForeignApi::class)
internal actual fun nativeStdoutSink(): RawSink {
    val fd = takeStdout()
    // the standard handle too, for the writes that go through it rather than through the file descriptor 1
    SetStdHandle(STD_OUTPUT_HANDLE, GetStdHandle(STD_ERROR_HANDLE))
    return ChunkedSink { bytes -> bytes.usePinned { platform.posix.write(fd, it.addressOf(0), bytes.size.convert()) } }
}

@OptIn(ExperimentalForeignApi::class)
private class WindowsStdinSource : RawSource {
    override fun readAtMostTo(
        sink: Buffer,
        byteCount: Long,
    ): Long {
        val capacity = byteCount.coerceAtMost(8192)
        val bytes = ByteArray(capacity.toInt())
        val bytesRead: Int =
            bytes.usePinned { pinned ->
                read(STDIN_FILENO, pinned.addressOf(0), capacity.convert())
            }
        return if (bytesRead <= 0) {
            -1L
        } else {
            sink.write(bytes, 0, bytesRead)
            bytesRead.toLong()
        }
    }

    override fun close() = Unit
}
