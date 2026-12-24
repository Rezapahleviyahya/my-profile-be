package com.reza.cms.service

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

/**
 * Notifies the frontend to revalidate its cached, tagged renders after a write.
 *
 * The frontend caches each data function with `cacheTag(...)` (see
 * my-profile-fe/src/lib/api.ts) and exposes a revalidation route that calls
 * Next's `revalidateTag`. We POST the affected tags to that route, guarded by a
 * shared secret.
 *
 * Disabled unless `revalidation.url` is set, so local dev and tests don't make
 * network calls. Failures are logged but never fail the write: the frontend
 * revalidates on its own schedule (cacheLife "days") regardless.
 */
@Service
class RevalidationService(
    @Value("\${revalidation.url:}") private val url: String,
    @Value("\${revalidation.secret:}") private val secret: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val client = RestClient.create()

    fun revalidate(vararg tags: String) {
        if (url.isBlank()) return
        try {
            val headers = HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
                if (secret.isNotBlank()) set("x-revalidate-secret", secret)
            }
            val body = mapOf("tags" to tags.toList())
            client.post()
                .uri(url)
                .headers { it.addAll(headers) }
                .body(HttpEntity(body, headers).body!!)
                .retrieve()
                .toBodilessEntity()
            log.info("Requested revalidation of tags {}", tags.toList())
        } catch (ex: Exception) {
            log.warn("Revalidation request failed for tags {}: {}", tags.toList(), ex.message)
        }
    }
}
