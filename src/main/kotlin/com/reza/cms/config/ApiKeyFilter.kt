package com.reza.cms.config

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.filter.OncePerRequestFilter
import java.security.MessageDigest
import java.nio.charset.StandardCharsets

/**
 * Minimal API-key auth for the admin API. Clients send the key in the
 * `x-api-key` header; it is compared to `admin.api-key` in constant time.
 *
 * If `admin.api-key` is blank the admin API is refused outright (fail closed),
 * so an unconfigured deployment can't expose unauthenticated writes.
 */
class ApiKeyFilter(private val expectedKey: String) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val provided = request.getHeader("x-api-key")
        if (expectedKey.isBlank() || provided == null || !constantTimeEquals(provided, expectedKey)) {
            log.warn("Rejected admin request to {} (missing or invalid API key)", request.requestURI)
            response.status = HttpStatus.UNAUTHORIZED.value()
            response.contentType = MediaType.APPLICATION_JSON_VALUE
            response.writer.write("""{"status":401,"error":"Unauthorized","message":"Valid x-api-key header required"}""")
            return
        }
        filterChain.doFilter(request, response)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(StandardCharsets.UTF_8), b.toByteArray(StandardCharsets.UTF_8))
}

@Configuration
class SecurityConfig {

    @Bean
    fun apiKeyFilterRegistration(
        @Value("\${admin.api-key:}") apiKey: String,
    ): FilterRegistrationBean<ApiKeyFilter> {
        val registration = FilterRegistrationBean(ApiKeyFilter(apiKey))
        registration.addUrlPatterns("/admin/*")
        registration.order = 1
        return registration
    }
}
