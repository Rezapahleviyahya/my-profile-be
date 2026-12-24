package com.reza.cms.admin

import com.reza.cms.dto.BlogPostDto
import com.reza.cms.dto.ExperienceDto
import com.reza.cms.dto.ProfileDto
import com.reza.cms.dto.ProjectDto
import com.reza.cms.dto.SkillDto
import com.reza.cms.service.ContentService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/**
 * Authenticated CMS editing API. Guarded by [ApiKeyFilter] (static API key in
 * the `x-api-key` header). Writes use PUT with a client-supplied id so create
 * and update share one idempotent path, matching the contract's string ids.
 */
@RestController
@RequestMapping("/admin")
class AdminController(private val content: ContentService) {

    // Profile (singleton)
    @PutMapping("/profile")
    fun putProfile(@Valid @RequestBody dto: ProfileDto): ProfileDto = content.upsertProfile(dto)

    // Projects
    @GetMapping("/projects")
    fun projects(): List<ProjectDto> = content.listProjects()

    @PutMapping("/projects/{id}")
    fun putProject(@PathVariable id: String, @Valid @RequestBody dto: ProjectDto): ProjectDto =
        content.saveProject(dto.copy(id = id))

    @DeleteMapping("/projects/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProject(@PathVariable id: String) = content.deleteProject(id)

    // Experience
    @GetMapping("/experience")
    fun experience(): List<ExperienceDto> = content.listExperience()

    @PutMapping("/experience/{id}")
    fun putExperience(@PathVariable id: String, @Valid @RequestBody dto: ExperienceDto): ExperienceDto =
        content.saveExperience(dto.copy(id = id))

    @DeleteMapping("/experience/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteExperience(@PathVariable id: String) = content.deleteExperience(id)

    // Skills
    @GetMapping("/skills")
    fun skills(): List<SkillDto> = content.listSkills()

    @PutMapping("/skills/{id}")
    fun putSkill(@PathVariable id: String, @Valid @RequestBody dto: SkillDto): SkillDto =
        content.saveSkill(dto.copy(id = id))

    @DeleteMapping("/skills/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteSkill(@PathVariable id: String) = content.deleteSkill(id)

    // Blog posts
    @GetMapping("/posts")
    fun posts(): List<BlogPostDto> = content.listPosts()

    @PutMapping("/posts/{id}")
    fun putPost(@PathVariable id: String, @Valid @RequestBody dto: BlogPostDto): BlogPostDto =
        content.savePost(dto.copy(id = id))

    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePost(@PathVariable id: String) = content.deletePost(id)
}
