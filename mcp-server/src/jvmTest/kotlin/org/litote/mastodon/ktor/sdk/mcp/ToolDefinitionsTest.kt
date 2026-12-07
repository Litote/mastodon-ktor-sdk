package org.litote.mastodon.ktor.sdk.mcp

import io.modelcontextprotocol.kotlin.sdk.types.Tool
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.litote.mastodon.ktor.sdk.configuration.SdkConfiguration
import org.litote.mastodon.ktor.sdk.read.SearchType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ToolDefinitionsTest {
    private fun Tool.property(name: String): JsonObject =
        assertNotNull(inputSchema.properties?.get(name), "$name of ${this.name}").jsonObject

    private fun JsonObject.enumValues(): List<String> = (assertNotNull(get("enum")) as JsonArray).map { (it as JsonPrimitive).content }

    @Test
    fun `WHEN MastodonMcpServer is constructed THEN it registers every tool definition`() {
        val server = MastodonMcpServer(SdkConfiguration(server = "fake.social", token = "fake-token"))

        assertEquals(mastodonTools.map { it.name }, server.toolNames)
    }

    @Test
    fun `GIVEN every tool THEN it has a title, a description and annotations matching its title`() {
        mastodonTools.forEach { tool ->
            val title = assertNotNull(tool.title, tool.name)
            assertTrue(assertNotNull(tool.description, tool.name).length > 100, tool.name)
            val annotations = assertNotNull(tool.annotations, tool.name)
            assertEquals(title, annotations.title)
            assertEquals(true, annotations.openWorldHint, tool.name)
        }
    }

    @Test
    fun `GIVEN every tool THEN every parameter has a description`() {
        mastodonTools.forEach { tool ->
            tool.inputSchema.properties.orEmpty().forEach { (name, schema) ->
                assertTrue(schema.jsonObject.containsKey("description"), "$name of ${tool.name}")
            }
        }
    }

    @Test
    fun `GIVEN read tools THEN they are read-only, idempotent and not destructive`() {
        listOf(getHomeTimelineTool, getNotificationsTool, searchTool).forEach { tool ->
            val annotations = assertNotNull(tool.annotations)
            assertEquals(true, annotations.readOnlyHint, tool.name)
            assertEquals(false, annotations.destructiveHint, tool.name)
            assertEquals(true, annotations.idempotentHint, tool.name)
        }
    }

    @Test
    fun `GIVEN publishing tools THEN they write, are not destructive and not idempotent`() {
        listOf(sendTextStatusTool, sendMediaStatusTool).forEach { tool ->
            val annotations = assertNotNull(tool.annotations)
            assertEquals(false, annotations.readOnlyHint, tool.name)
            assertEquals(false, annotations.destructiveHint, tool.name)
            assertEquals(false, annotations.idempotentHint, tool.name)
        }
    }

    @Test
    fun `GIVEN delete_status THEN it is destructive and idempotent`() {
        val annotations = assertNotNull(deleteStatusTool.annotations)

        assertEquals(false, annotations.readOnlyHint)
        assertEquals(true, annotations.destructiveHint)
        assertEquals(true, annotations.idempotentHint)
    }

    @Test
    fun `GIVEN publishing tools THEN visibility is an enum of the Mastodon visibilities`() {
        listOf(sendTextStatusTool, sendMediaStatusTool).forEach { tool ->
            assertEquals(listOf("public", "unlisted", "private", "direct"), tool.property(ARG_VISIBILITY).enumValues())
        }
    }

    @Test
    fun `GIVEN search THEN type is an enum of the search types`() {
        assertEquals(
            SearchType.entries.map { it.name.lowercase() },
            searchTool.property(ARG_TYPE).enumValues(),
        )
    }

    @Test
    fun `GIVEN read tools THEN limit declares its bounds and default`() {
        listOf(getHomeTimelineTool, getNotificationsTool, searchTool).forEach { tool ->
            val limit = tool.property(ARG_LIMIT)
            assertEquals(JsonPrimitive(1), limit["minimum"], tool.name)
            assertEquals(JsonPrimitive(40), limit["maximum"], tool.name)
            assertEquals(JsonPrimitive(20), limit["default"], tool.name)
        }
    }

    @Test
    fun `GIVEN server instructions THEN they name every tool`() {
        mastodonTools.forEach { tool ->
            assertTrue(SERVER_INSTRUCTIONS.contains(tool.name), tool.name)
        }
        assertFalse(SERVER_INSTRUCTIONS.isBlank())
    }
}
