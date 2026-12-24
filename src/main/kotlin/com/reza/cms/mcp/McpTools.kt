package com.reza.cms.mcp

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.reza.cms.dto.BlogPostDto
import com.reza.cms.dto.ExperienceDto
import com.reza.cms.dto.ProfileDto
import com.reza.cms.dto.ProjectDto
import com.reza.cms.dto.SkillDto
import com.reza.cms.service.ContentService
import com.reza.cms.service.NotFoundException
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

/**
 * The CMS content operations exposed as MCP tools. Each tool reads or writes
 * through the same [ContentService] the REST API uses, so behaviour (sorting,
 * HTML sanitization, frontend revalidation) is identical.
 *
 * Tool schemas are hand-written JSON Schema objects describing the arguments.
 * Write tools accept the full content object matching the frontend contract.
 */
@Component
@Profile("mcp")
class McpTools(
    private val content: ContentService,
    private val mapper: ObjectMapper,
) {

    private data class Tool(
        val name: String,
        val description: String,
        val inputSchema: JsonNode,
        val handler: (JsonNode) -> String,
    )

    private val tools: Map<String, Tool> = buildTools()

    fun listToolsJson(): JsonNode {
        val result = mapper.createObjectNode()
        val arr = mapper.createArrayNode()
        tools.values.forEach { tool ->
            val node = mapper.createObjectNode()
            node.put("name", tool.name)
            node.put("description", tool.description)
            node.set<JsonNode>("inputSchema", tool.inputSchema)
            arr.add(node)
        }
        result.set<JsonNode>("tools", arr)
        return result
    }

    fun call(name: String, arguments: JsonNode): String {
        val tool = tools[name] ?: throw McpToolException("Unknown tool: $name")
        return try {
            tool.handler(arguments)
        } catch (ex: NotFoundException) {
            throw McpToolException(ex.message ?: "Not found")
        } catch (ex: IllegalArgumentException) {
            throw McpToolException("Invalid arguments: ${ex.message}")
        }
    }

    private fun json(value: Any?): String = mapper.writeValueAsString(value)

    private fun objectSchema(
        properties: Map<String, Map<String, Any>>,
        required: List<String>,
    ): JsonNode {
        val schema = mapper.createObjectNode()
        schema.put("type", "object")
        val props = mapper.createObjectNode()
        properties.forEach { (key, spec) ->
            props.set<JsonNode>(key, mapper.valueToTree(spec))
        }
        schema.set<JsonNode>("properties", props)
        val req = mapper.createArrayNode()
        required.forEach { req.add(it) }
        schema.set<JsonNode>("required", req)
        return schema
    }

    private fun emptySchema(): JsonNode =
        objectSchema(emptyMap(), emptyList())

    private fun slugSchema(entity: String): JsonNode = objectSchema(
        properties = mapOf("slug" to mapOf("type" to "string", "description" to "The $entity slug")),
        required = listOf("slug"),
    )

    private fun idSchema(entity: String): JsonNode = objectSchema(
        properties = mapOf("id" to mapOf("type" to "string", "description" to "The $entity id")),
        required = listOf("id"),
    )

    private fun contentObjectSchema(entity: String): JsonNode = objectSchema(
        properties = mapOf(
            entity to mapOf(
                "type" to "object",
                "description" to "The full $entity object matching the frontend contract",
            ),
        ),
        required = listOf(entity),
    )

    private fun <T> parseArg(arguments: JsonNode, field: String, type: Class<T>): T {
        val node = arguments.get(field) ?: throw IllegalArgumentException("Missing field '$field'")
        return mapper.treeToValue(node, type)
    }

    private fun requireText(arguments: JsonNode, field: String): String {
        val node = arguments.get(field)
        if (node == null || node.isNull || !node.isTextual) {
            throw IllegalArgumentException("Missing or non-string field '$field'")
        }
        return node.asText()
    }

    private fun buildTools(): Map<String, Tool> {
        val list = listOf(
            Tool("get_profile", "Get the site owner's profile.", emptySchema()) {
                json(content.getProfile())
            },
            Tool("set_profile", "Create or update the profile. Argument: profile object.",
                contentObjectSchema("profile")) { args ->
                val dto = parseArg(args, "profile", ProfileDto::class.java)
                json(content.upsertProfile(dto))
            },

            Tool("list_projects", "List all projects.", emptySchema()) {
                json(content.listProjects())
            },
            Tool("get_project", "Get one project by slug.", slugSchema("project")) { args ->
                json(content.getProjectBySlug(requireText(args, "slug")))
            },
            Tool("save_project", "Create or update a project. Argument: project object (must include id).",
                contentObjectSchema("project")) { args ->
                json(content.saveProject(parseArg(args, "project", ProjectDto::class.java)))
            },
            Tool("delete_project", "Delete a project by id.", idSchema("project")) { args ->
                content.deleteProject(requireText(args, "id"))
                """{"deleted":true}"""
            },

            Tool("list_experience", "List all experience entries (newest first).", emptySchema()) {
                json(content.listExperience())
            },
            Tool("save_experience", "Create or update an experience entry. Argument: experience object (must include id).",
                contentObjectSchema("experience")) { args ->
                json(content.saveExperience(parseArg(args, "experience", ExperienceDto::class.java)))
            },
            Tool("delete_experience", "Delete an experience entry by id.", idSchema("experience")) { args ->
                content.deleteExperience(requireText(args, "id"))
                """{"deleted":true}"""
            },

            Tool("list_skills", "List all skills.", emptySchema()) {
                json(content.listSkills())
            },
            Tool("save_skill", "Create or update a skill. Argument: skill object (must include id).",
                contentObjectSchema("skill")) { args ->
                json(content.saveSkill(parseArg(args, "skill", SkillDto::class.java)))
            },
            Tool("delete_skill", "Delete a skill by id.", idSchema("skill")) { args ->
                content.deleteSkill(requireText(args, "id"))
                """{"deleted":true}"""
            },

            Tool("list_posts", "List all blog posts (newest first).", emptySchema()) {
                json(content.listPosts())
            },
            Tool("get_post", "Get one blog post by slug.", slugSchema("post")) { args ->
                json(content.getPostBySlug(requireText(args, "slug")))
            },
            Tool("save_post", "Create or update a blog post (HTML is sanitized server-side). Argument: post object (must include id).",
                contentObjectSchema("post")) { args ->
                json(content.savePost(parseArg(args, "post", BlogPostDto::class.java)))
            },
            Tool("delete_post", "Delete a blog post by id.", idSchema("post")) { args ->
                content.deletePost(requireText(args, "id"))
                """{"deleted":true}"""
            },
        )
        return list.associateBy { it.name }
    }
}
