package org.litote.mastodon.ktor.sdk.mcp

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import platform.posix.STDERR_FILENO
import platform.posix.STDOUT_FILENO
import platform.posix.close
import platform.posix.dup
import platform.posix.dup2
import platform.posix.fstat
import platform.posix.stat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalForeignApi::class)
class StdoutRedirectionTest {
    private fun fileOf(fd: Int): Pair<ULong, ULong> =
        memScoped {
            val info = alloc<stat>()
            check(fstat(fd, info.ptr) == 0) { "fstat($fd) failed" }
            info.st_dev to info.st_ino
        }

    @Test
    fun `GIVEN stdout WHEN takeStdout THEN the MCP output is the original stdout and stdout writes to stderr`() {
        val savedStdout = dup(STDOUT_FILENO)
        val originalStdout = fileOf(STDOUT_FILENO)
        try {
            val mcpOutput = takeStdout()

            assertNotEquals(STDOUT_FILENO, mcpOutput)
            assertEquals(originalStdout, fileOf(mcpOutput))
            assertEquals(fileOf(STDERR_FILENO), fileOf(STDOUT_FILENO))
            close(mcpOutput)
        } finally {
            dup2(savedStdout, STDOUT_FILENO)
            close(savedStdout)
        }
    }
}
