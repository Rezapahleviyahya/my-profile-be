package com.reza.cms.service

import org.jsoup.Jsoup
import org.jsoup.safety.Safelist
import org.springframework.stereotype.Component

/**
 * Sanitizes CMS-authored HTML before it is stored and served. The frontend
 * renders `contentHtml` directly (dangerouslySetInnerHTML), so the contract
 * requires the server to sanitize. We use a conservative allow-list that
 * covers the markup the blog uses (headings, paragraphs, lists, links, code,
 * emphasis, images) and strips anything else, including scripts and event
 * handlers.
 */
@Component
class HtmlSanitizer {

    private val safelist: Safelist = Safelist.basic()
        .addTags("h1", "h2", "h3", "h4", "h5", "h6", "pre", "figure", "figcaption", "hr")
        .addTags("img")
        .addAttributes("img", "src", "alt", "title", "width", "height")
        .addProtocols("img", "src", "http", "https")
        .addAttributes("a", "rel", "target")
        .addProtocols("a", "href", "http", "https", "mailto")

    fun sanitize(html: String): String = Jsoup.clean(html, safelist)
}
