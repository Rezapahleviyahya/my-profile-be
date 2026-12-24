package com.reza.cms.web

import com.reza.cms.dto.BlogPostDto
import com.reza.cms.dto.ExperienceDto
import com.reza.cms.dto.ProfileDto
import com.reza.cms.dto.ProjectDto
import com.reza.cms.dto.SkillDto
import com.reza.cms.service.ContentService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

/**
 * Public, read-only API consumed by the frontend. Paths and response shapes
 * match my-profile-fe/src/lib/schemas.ts and the contract table in its README.
 *
 * Detail endpoints return 404 for unknown slugs (via NotFoundException ->
 * ApiExceptionHandler), which the frontend maps to its not-found page.
 */
@RestController
class PublicController(private val content: ContentService) {

    @GetMapping("/profile")
    fun profile(): ProfileDto = content.getProfile()

    @GetMapping("/projects")
    fun projects(): List<ProjectDto> = content.listProjects()

    @GetMapping("/projects/{slug}")
    fun project(@PathVariable slug: String): ProjectDto = content.getProjectBySlug(slug)

    @GetMapping("/experience")
    fun experience(): List<ExperienceDto> = content.listExperience()

    @GetMapping("/skills")
    fun skills(): List<SkillDto> = content.listSkills()

    @GetMapping("/posts")
    fun posts(): List<BlogPostDto> = content.listPosts()

    @GetMapping("/posts/{slug}")
    fun post(@PathVariable slug: String): BlogPostDto = content.getPostBySlug(slug)
}
