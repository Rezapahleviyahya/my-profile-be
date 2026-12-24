package com.reza.cms

import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.put

/**
 * Verifies admin API-key auth and that writes persist, sanitize HTML, and are
 * then visible through the public API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminApiTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `admin write without API key is rejected`() {
        mockMvc.put("/admin/skills/s99") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"id":"s99","name":"Rust","category":"Languages","level":3}"""
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    fun `admin write with valid key persists and appears in public API`() {
        mockMvc.put("/admin/skills/s99") {
            header("x-api-key", "test-key")
            contentType = MediaType.APPLICATION_JSON
            content = """{"id":"s99","name":"Rust","category":"Languages","level":3}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Rust") }
        }

        mockMvc.get("/skills").andExpect {
            status { isOk() }
            jsonPath("$[?(@.id == 's99')].name") { value("Rust") }
        }
    }

    @Test
    fun `blog post HTML is sanitized on write`() {
        val body = """
            {
              "id":"bx","slug":"xss-test","title":"XSS","excerpt":"e",
              "contentHtml":"<p>ok</p><script>alert(1)</script>",
              "publishedAt":"2024-01-01T00:00:00.000Z","tags":[]
            }
        """.trimIndent()

        mockMvc.put("/admin/posts/bx") {
            header("x-api-key", "test-key")
            contentType = MediaType.APPLICATION_JSON
            content = body
        }.andExpect {
            status { isOk() }
        }

        mockMvc.get("/posts/xss-test").andExpect {
            status { isOk() }
            // The <script> tag is stripped; the safe markup remains.
            jsonPath("$.contentHtml") { value(containsString("<p>ok</p>")) }
            jsonPath("$.contentHtml") { value(not(containsString("script"))) }
        }
    }

    @Test
    fun `admin validation rejects a bad skill level`() {
        mockMvc.put("/admin/skills/sbad") {
            header("x-api-key", "test-key")
            contentType = MediaType.APPLICATION_JSON
            content = """{"id":"sbad","name":"X","category":"Y","level":9}"""
        }.andExpect {
            status { isBadRequest() }
        }
    }
}
