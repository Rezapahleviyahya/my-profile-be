package com.reza.cms.mcp

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintStream

/**
 * Model Context Protocol server over stdio.
 *
 * This implements the MCP wire protocol directly (JSON-RPC 2.0: `initialize`,
 * `tools/list`, `tools/call`, plus the `notifications/initialized` and
 * `ping` lifecycle messages). It deliberately avoids a heavyweight SDK so the
 * build stays dependency-light and the protocol version is explicit.
 *
 * Active only under the `mcp` Spring profile, where the web server is off
 * (see application-mcp.yaml). stdout carries protocol frames only; everything
 * else is logged to stderr so it can never corrupt the JSON-RPC stream.
 *
 * Framing: newline-delimited JSON (one JSON-RPC message per line), which is
 * what stdio MCP clients such as Kiro and Claude Desktop use.
 */
@Component
@Profile("mcp")
class McpStdioServer(
    private val tools: McpTools,
    private val mapper: ObjectMapper,
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)
    private val protocolVersion = "2024-11-05"

    override fun run(args: ApplicationArguments) {
        // Capture the real stdout before anything else can grab it, then keep
        // it exclusively for protocol frames.
        val out: PrintStream = System.out
        val reader = BufferedReader(InputStreamReader(System.`in`, Charsets.UTF_8))

        log.info("MCP stdio server started (protocol {})", protocolVersion)

        reader.lineSequence().forEach { line ->
            if (line.isBlank()) return@forEach
            val response = try {
                handle(mapper.readTree(line))
            } catch (ex: Exception) {
                log.error("Failed to handle MCP message", ex)
                errorResponse(null, -32700, "Parse error: ${ex.message}")
            }
            // Notifications produce no response.
            if (response != null) {
                synchronized(out) {
                    out.println(mapper.writeValueAsString(response))
                    out.flush()
                }
            }
        }
        log.info("MCP stdio server stdin closed; shutting down")
    }

    private fun handle(request: JsonNode): JsonNode? {
        val method = request.path("method").asText()
        val id = request.get("id")
        return when (method) {
            "initialize" -> initializeResult(id)
            "notifications/initialized" -> null // lifecycle notification, no reply
            "ping" -> result(id, mapper.createObjectNode())
            "tools/list" -> result(id, tools.listToolsJson())
            "tools/call" -> handleToolCall(id, request.path("params"))
            else -> if (id == null) null
            else errorResponse(id, -32601, "Method not found: $method")
        }
    }

    private fun handleToolCall(id: JsonNode?, params: JsonNode): JsonNode {
        val name = params.path("name").asText()
        val arguments = params.get("arguments") ?: mapper.createObjectNode()
        return try {
            val resultText = tools.call(name, arguments)
            val content = mapper.createObjectNode()
            val arr = mapper.createArrayNode()
            val textNode = mapper.createObjectNode()
            textNode.put("type", "text")
            textNode.put("text", resultText)
            arr.add(textNode)
            content.set<JsonNode>("content", arr)
            content.put("isError", false)
            result(id, content)
        } catch (ex: McpToolException) {
            // Tool errors are reported inside the result with isError=true,
            // per the MCP spec, not as JSON-RPC protocol errors.
            val content = mapper.createObjectNode()
            val arr = mapper.createArrayNode()
            val textNode = mapper.createObjectNode()
            textNode.put("type", "text")
            textNode.put("text", ex.message ?: "Tool error")
            arr.add(textNode)
            content.set<JsonNode>("content", arr)
            content.put("isError", true)
            result(id, content)
        }
    }

    private fun initializeResult(id: JsonNode?): JsonNode {
        val result = mapper.createObjectNode()
        result.put("protocolVersion", protocolVersion)
        val capabilities = mapper.createObjectNode()
        val toolsCap = mapper.createObjectNode()
        toolsCap.put("listChanged", false)
        capabilities.set<JsonNode>("tools", toolsCap)
        result.set<JsonNode>("capabilities", capabilities)
        val serverInfo = mapper.createObjectNode()
        serverInfo.put("name", "my-profile-cms")
        serverInfo.put("version", "0.1.0")
        result.set<JsonNode>("serverInfo", serverInfo)
        return result(id, result)
    }

    private fun result(id: JsonNode?, result: JsonNode): ObjectNode {
        val node = mapper.createObjectNode()
        node.put("jsonrpc", "2.0")
        if (id != null) node.set<JsonNode>("id", id) else node.putNull("id")
        node.set<JsonNode>("result", result)
        return node
    }

    private fun errorResponse(id: JsonNode?, code: Int, message: String): ObjectNode {
        val node = mapper.createObjectNode()
        node.put("jsonrpc", "2.0")
        if (id != null) node.set<JsonNode>("id", id) else node.putNull("id")
        val error = mapper.createObjectNode()
        error.put("code", code)
        error.put("message", message)
        node.set<JsonNode>("error", error)
        return node
    }
}

/** Raised by a tool to signal a user-facing error (reported via isError). */
class McpToolException(message: String) : RuntimeException(message)
