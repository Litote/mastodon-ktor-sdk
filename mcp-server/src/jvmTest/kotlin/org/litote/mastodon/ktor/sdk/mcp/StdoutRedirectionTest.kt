package org.litote.mastodon.ktor.sdk.mcp

import kotlin.test.Test
import kotlin.test.assertSame

class StdoutRedirectionTest {
    @Test
    fun `GIVEN System out WHEN takeStdout THEN the MCP output is the original System out and System out is System err`() {
        val originalOut = System.out
        try {
            val mcpOutput = takeStdout()

            assertSame(originalOut, mcpOutput)
            assertSame(System.err, System.out)
        } finally {
            System.setOut(originalOut)
        }
    }
}
