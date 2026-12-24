package com.reza.cms.domain

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Embeddable
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OrderColumn
import jakarta.persistence.Table

/**
 * JPA entities backing the CMS. Field names and shapes mirror the frontend's
 * Zod contract (see my-profile-fe/src/lib/schemas.ts) so the mapping to the
 * public response DTOs is direct.
 *
 * String ids/slugs are chosen by the CMS (not DB-generated) to match the
 * contract, which uses opaque string ids and human-authored slugs.
 */

@Embeddable
class Link(
    @Column(nullable = false) var label: String = "",
    @Column(nullable = false, length = 2048) var url: String = "",
)

@Embeddable
class Social(
    @Column(nullable = false) var platform: String = "",
    @Column(nullable = false) var label: String = "",
    @Column(nullable = false, length = 2048) var url: String = "",
)

@Embeddable
class ImageRef(
    @Column(length = 2048) var src: String = "",
    @Column var alt: String = "",
    @Column var width: Int? = null,
    @Column var height: Int? = null,
)

/**
 * The site owner's profile. A singleton row; we use a fixed id.
 */
@Entity
@Table(name = "profile")
class ProfileEntity(
    @Id
    @Column(name = "id")
    var id: String = SINGLETON_ID,

    @Column(nullable = false) var name: String = "",
    @Column(nullable = false) var headline: String = "",
    @Column(nullable = false, columnDefinition = "text") var bio: String = "",
    @Column(nullable = false) var email: String = "",
    @Column(length = 2048) var resumeUrl: String? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profile_social", joinColumns = [JoinColumn(name = "profile_id")])
    @OrderColumn(name = "position")
    var socials: MutableList<Social> = mutableListOf(),
) {
    companion object {
        const val SINGLETON_ID = "profile"
    }
}

@Entity
@Table(name = "project")
class ProjectEntity(
    @Id @Column(name = "id") var id: String = "",
    @Column(nullable = false, unique = true) var slug: String = "",
    @Column(nullable = false) var title: String = "",
    @Column(nullable = false, columnDefinition = "text") var summary: String = "",
    @Column(nullable = false, columnDefinition = "text") var description: String = "",
    @Column(nullable = false) var featured: Boolean = false,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "project_tag", joinColumns = [JoinColumn(name = "project_id")])
    @OrderColumn(name = "position")
    @Column(name = "tag")
    var tags: MutableList<String> = mutableListOf(),

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "project_link", joinColumns = [JoinColumn(name = "project_id")])
    @OrderColumn(name = "position")
    var links: MutableList<Link> = mutableListOf(),

    @Embedded
    var coverImage: ImageRef? = null,
)

@Entity
@Table(name = "experience")
class ExperienceEntity(
    @Id @Column(name = "id") var id: String = "",
    @Column(nullable = false) var role: String = "",
    @Column(nullable = false) var company: String = "",
    /** ISO date string (YYYY-MM-DD). Stored as text to match the contract exactly. */
    @Column(nullable = false) var startDate: String = "",
    @Column var endDate: String? = null,
    @Column var location: String? = null,
    @Column(nullable = false, columnDefinition = "text") var description: String = "",

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "experience_highlight", joinColumns = [JoinColumn(name = "experience_id")])
    @OrderColumn(name = "position")
    @Column(name = "highlight", columnDefinition = "text")
    var highlights: MutableList<String> = mutableListOf(),
)

@Entity
@Table(name = "skill")
class SkillEntity(
    @Id @Column(name = "id") var id: String = "",
    @Column(nullable = false) var name: String = "",
    @Column(nullable = false) var category: String = "",
    @Column var level: Int? = null,
)

@Entity
@Table(name = "blog_post")
class BlogPostEntity(
    @Id @Column(name = "id") var id: String = "",
    @Column(nullable = false, unique = true) var slug: String = "",
    @Column(nullable = false) var title: String = "",
    @Column(nullable = false, columnDefinition = "text") var excerpt: String = "",
    /** Sanitized HTML body. */
    @Column(nullable = false, columnDefinition = "text") var contentHtml: String = "",
    /** ISO datetime string. */
    @Column(nullable = false) var publishedAt: String = "",

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "blog_post_tag", joinColumns = [JoinColumn(name = "post_id")])
    @OrderColumn(name = "position")
    @Column(name = "tag")
    var tags: MutableList<String> = mutableListOf(),

    @Embedded
    var coverImage: ImageRef? = null,
)
