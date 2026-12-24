package com.reza.cms

import com.fasterxml.jackson.databind.ObjectMapper
import com.reza.cms.mcp.McpToolException
import com.reza.cms.mcp.McpTools
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

/**
 * Exercises the MCP tool layer directly. Activates both `test` and `mcp`
 * profiles so the MCP beans load, but drives McpTools in-process rather than
 * over stdio.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test", "mcp")
class McpToolsTest {

    @Autowired
    lateinit var tools: McpTools

    @Autowired
    lateinit var mapper: ObjectMapper

    @Test
    fun `tools list exposes the content tools`() {
        val list = tools.listToolsJson()
        val names = list.path("tools").map { it.path("name").asText() }
        assertTrue(names.contains("list_projects"))
        assertTrue(names.contains("save_post"))
        assertTrue(names.contains("get_profile"))
    }

    @Test
    fun `list_projects returns seeded projects as JSON`() {
        val result = tools.call("list_projects", mapper.createObjectNode())
        val parsed = mapper.readTree(result)
        assertTrue(parsed.isArray)
        assertTrue(parsed.size() >= 3)
    }

    @Test
    fun `save_skill then list_skills reflects the change`() {
        val args = mapper.createObjectNode()
        args.set<com.fasterxml.jackson.databind.JsonNode>(
            "skill",
            mapper.readTree("""{"id":"mcp1","name":"Kotlin","category":"Languages","level":5}"""),
        )
        tools.call("save_skill", args)

        val listed = mapper.readTree(tools.call("list_skills", mapper.createObjectNode()))
        assertTrue(listed.any { it.path("id").asText() == "mcp1" })
    }

    @Test
    fun `get_project with unknown slug reports a tool error`() {
        val args = mapper.createObjectNode()
        args.put("slug", "no-such-slug")
        assertThrows(McpToolException::class.java) {
            tools.call("get_project", args)
        }
    }

    @Test
    fun `unknown tool name is a tool error`() {
        assertThrows(McpToolException::class.java) {
            tools.call("not_a_tool", mapper.createObjectNode())
        }
    }
}
