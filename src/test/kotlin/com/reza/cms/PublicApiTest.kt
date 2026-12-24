package com.reza.cms

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

/**
 * Verifies the public read API against the frontend contract: paths, response
 * shapes, seed content, sorting, and 404 behaviour. Runs on H2 with the seed
 * migration applied, so it asserts the exact content the frontend expects.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicApiTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `GET profile returns the seeded profile`() {
        mockMvc.get("/profile").andExpect {
            status { isOk() }
            content { contentTypeCompatibleWith("application/json") }
            jsonPath("$.name") { value("Reza Azizi") }
            jsonPath("$.email") { value("reza@example.com") }
            jsonPath("$.socials.length()") { value(3) }
            jsonPath("$.socials[0].platform") { value("github") }
        }
    }

    @Test
    fun `GET projects returns featured first`() {
        mockMvc.get("/projects").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(3) }
            // Both featured projects sort ahead of the non-featured one.
            jsonPath("$[2].featured") { value(false) }
            jsonPath("$[2].slug") { value("cli-toolkit") }
        }
    }

    @Test
    fun `GET project by slug returns the project`() {
        mockMvc.get("/projects/design-system").andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Enterprise Design System") }
            jsonPath("$.tags.length()") { value(4) }
            jsonPath("$.links[0].label") { value("Case study") }
        }
    }

    @Test
    fun `GET project by unknown slug returns 404`() {
        mockMvc.get("/projects/does-not-exist").andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
        }
    }

    @Test
    fun `GET experience is sorted newest first`() {
        mockMvc.get("/experience").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(3) }
            jsonPath("$[0].id") { value("e1") }
            jsonPath("$[2].id") { value("e3") }
            // Current role omits endDate (contract: optional).
            jsonPath("$[0].endDate") { doesNotExist() }
        }
    }

    @Test
    fun `GET skills returns all skills`() {
        mockMvc.get("/skills").andExpect {
            status { isOk() }
            // At least the 11 seeded skills (other tests may add more).
            jsonPath("$.length()") { value(org.hamcrest.Matchers.greaterThanOrEqualTo(11)) }
            jsonPath("$[0].category") { exists() }
            jsonPath("$[?(@.id == 's1')].name") { value("TypeScript") }
        }
    }

    @Test
    fun `GET posts is sorted newest first`() {
        mockMvc.get("/posts").andExpect {
            status { isOk() }
            // At least the 2 seeded posts (other tests may add more). The
            // newest seeded post sorts first among them.
            jsonPath("$.length()") { value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)) }
            jsonPath("$[0].slug") { value("server-components-in-practice") }
        }
    }

    @Test
    fun `GET post by slug returns the post`() {
        mockMvc.get("/posts/formal-design-systems").andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Keeping a Design System Formal and Calm") }
            jsonPath("$.contentHtml") { exists() }
        }
    }

    @Test
    fun `GET post by unknown slug returns 404`() {
        mockMvc.get("/posts/nope").andExpect {
            status { isNotFound() }
        }
    }
}
