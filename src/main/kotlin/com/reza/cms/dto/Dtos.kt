package com.reza.cms.dto

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

/**
 * Response/request DTOs. These are the public API contract and match the Zod
 * schemas in my-profile-fe/src/lib/schemas.ts field-for-field.
 *
 * `@JsonInclude(NON_NULL)` means optional fields (endDate, location, level,
 * coverImage, resumeUrl) are omitted when null, which Zod's `.optional()`
 * accepts. Arrays always serialize (never null) to match the `.default([])`.
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
data class LinkDto(
    @field:NotBlank val label: String,
    @field:NotBlank val url: String,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SocialDto(
    @field:NotBlank val platform: String,
    @field:NotBlank val label: String,
    @field:NotBlank val url: String,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImageRefDto(
    @field:NotBlank val src: String,
    val alt: String,
    val width: Int? = null,
    val height: Int? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ProfileDto(
    @field:NotBlank val name: String,
    @field:NotBlank val headline: String,
    @field:NotBlank val bio: String,
    @field:NotBlank @field:Email val email: String,
    val socials: List<SocialDto> = emptyList(),
    val resumeUrl: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ProjectDto(
    @field:NotBlank val id: String,
    @field:NotBlank val slug: String,
    @field:NotBlank val title: String,
    @field:NotBlank val summary: String,
    @field:NotBlank val description: String,
    val tags: List<String> = emptyList(),
    @field:Valid val links: List<LinkDto> = emptyList(),
    @field:Valid val coverImage: ImageRefDto? = null,
    val featured: Boolean = false,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ExperienceDto(
    @field:NotBlank val id: String,
    @field:NotBlank val role: String,
    @field:NotBlank val company: String,
    @field:NotBlank val startDate: String,
    val endDate: String? = null,
    val location: String? = null,
    @field:NotBlank val description: String,
    val highlights: List<String> = emptyList(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SkillDto(
    @field:NotBlank val id: String,
    @field:NotBlank val name: String,
    @field:NotBlank val category: String,
    @field:Min(1) @field:Max(5) val level: Int? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class BlogPostDto(
    @field:NotBlank val id: String,
    @field:NotBlank val slug: String,
    @field:NotBlank val title: String,
    @field:NotBlank val excerpt: String,
    @field:NotBlank val contentHtml: String,
    @field:NotBlank val publishedAt: String,
    val tags: List<String> = emptyList(),
    @field:Valid val coverImage: ImageRefDto? = null,
)
