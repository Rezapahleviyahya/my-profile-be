package com.reza.cms.service

import com.reza.cms.domain.BlogPostEntity
import com.reza.cms.domain.ExperienceEntity
import com.reza.cms.domain.ProfileEntity
import com.reza.cms.domain.ProjectEntity
import com.reza.cms.domain.SkillEntity
import com.reza.cms.dto.BlogPostDto
import com.reza.cms.dto.ExperienceDto
import com.reza.cms.dto.ProfileDto
import com.reza.cms.dto.ProjectDto
import com.reza.cms.dto.SkillDto
import com.reza.cms.repository.BlogPostRepository
import com.reza.cms.repository.ExperienceRepository
import com.reza.cms.repository.ProfileRepository
import com.reza.cms.repository.ProjectRepository
import com.reza.cms.repository.SkillRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** Thrown when a requested resource does not exist; mapped to HTTP 404. */
class NotFoundException(message: String) : RuntimeException(message)

/**
 * Single service for both the public read API and the admin CRUD / MCP tools.
 * Reads sort to match the frontend's expectations; the frontend also sorts, so
 * sorting here is belt-and-braces and keeps non-sorting clients (MCP) sane.
 *
 * Every write runs through [RevalidationService] so the frontend's cached,
 * tagged renders are refreshed on demand.
 */
@Service
@Transactional
class ContentService(
    private val profileRepo: ProfileRepository,
    private val projectRepo: ProjectRepository,
    private val experienceRepo: ExperienceRepository,
    private val skillRepo: SkillRepository,
    private val postRepo: BlogPostRepository,
    private val sanitizer: HtmlSanitizer,
    private val revalidation: RevalidationService,
) {

    // ---- Profile ----

    @Transactional(readOnly = true)
    fun getProfile(): ProfileDto =
        profileRepo.findById(ProfileEntity.SINGLETON_ID).orElseThrow {
            NotFoundException("Profile has not been configured")
        }.toDto()

    fun upsertProfile(dto: ProfileDto): ProfileDto {
        val entity = profileRepo.findById(ProfileEntity.SINGLETON_ID)
            .orElseGet { ProfileEntity(id = ProfileEntity.SINGLETON_ID) }
        entity.name = dto.name
        entity.headline = dto.headline
        entity.bio = dto.bio
        entity.email = dto.email
        entity.resumeUrl = dto.resumeUrl
        entity.socials = dto.socials.map { it.toEntity() }.toMutableList()
        val saved = profileRepo.save(entity).toDto()
        revalidation.revalidate("profile")
        return saved
    }

    // ---- Projects ----

    @Transactional(readOnly = true)
    fun listProjects(): List<ProjectDto> =
        projectRepo.findAll()
            .sortedWith(compareByDescending<ProjectEntity> { it.featured }.thenBy { it.title })
            .map { it.toDto() }

    @Transactional(readOnly = true)
    fun getProjectBySlug(slug: String): ProjectDto =
        (projectRepo.findBySlug(slug) ?: throw NotFoundException("No project with slug '$slug'")).toDto()

    fun saveProject(dto: ProjectDto): ProjectDto {
        val entity = projectRepo.findById(dto.id).orElseGet { ProjectEntity(id = dto.id) }
        entity.slug = dto.slug
        entity.title = dto.title
        entity.summary = dto.summary
        entity.description = dto.description
        entity.featured = dto.featured
        entity.tags = dto.tags.toMutableList()
        entity.links = dto.links.map { it.toEntity() }.toMutableList()
        entity.coverImage = dto.coverImage?.toEntity()
        val saved = projectRepo.save(entity).toDto()
        revalidation.revalidate("projects", "project-${dto.slug}")
        return saved
    }

    fun deleteProject(id: String) {
        val entity = projectRepo.findById(id).orElseThrow { NotFoundException("No project with id '$id'") }
        projectRepo.delete(entity)
        revalidation.revalidate("projects", "project-${entity.slug}")
    }

    // ---- Experience ----

    @Transactional(readOnly = true)
    fun listExperience(): List<ExperienceDto> =
        experienceRepo.findAll()
            .sortedByDescending { it.startDate }
            .map { it.toDto() }

    fun saveExperience(dto: ExperienceDto): ExperienceDto {
        val entity = experienceRepo.findById(dto.id).orElseGet { ExperienceEntity(id = dto.id) }
        entity.role = dto.role
        entity.company = dto.company
        entity.startDate = dto.startDate
        entity.endDate = dto.endDate
        entity.location = dto.location
        entity.description = dto.description
        entity.highlights = dto.highlights.toMutableList()
        val saved = experienceRepo.save(entity).toDto()
        revalidation.revalidate("experience")
        return saved
    }

    fun deleteExperience(id: String) {
        if (!experienceRepo.existsById(id)) throw NotFoundException("No experience with id '$id'")
        experienceRepo.deleteById(id)
        revalidation.revalidate("experience")
    }

    // ---- Skills ----

    @Transactional(readOnly = true)
    fun listSkills(): List<SkillDto> =
        skillRepo.findAll().map { it.toDto() }

    fun saveSkill(dto: SkillDto): SkillDto {
        val entity = skillRepo.findById(dto.id).orElseGet { SkillEntity(id = dto.id) }
        entity.name = dto.name
        entity.category = dto.category
        entity.level = dto.level
        val saved = skillRepo.save(entity).toDto()
        revalidation.revalidate("skills")
        return saved
    }

    fun deleteSkill(id: String) {
        if (!skillRepo.existsById(id)) throw NotFoundException("No skill with id '$id'")
        skillRepo.deleteById(id)
        revalidation.revalidate("skills")
    }

    // ---- Blog posts ----

    @Transactional(readOnly = true)
    fun listPosts(): List<BlogPostDto> =
        postRepo.findAll()
            .sortedByDescending { it.publishedAt }
            .map { it.toDto() }

    @Transactional(readOnly = true)
    fun getPostBySlug(slug: String): BlogPostDto =
        (postRepo.findBySlug(slug) ?: throw NotFoundException("No post with slug '$slug'")).toDto()

    fun savePost(dto: BlogPostDto): BlogPostDto {
        val entity = postRepo.findById(dto.id).orElseGet { BlogPostEntity(id = dto.id) }
        entity.slug = dto.slug
        entity.title = dto.title
        entity.excerpt = dto.excerpt
        // Sanitize before persisting: contentHtml is rendered directly by the FE.
        entity.contentHtml = sanitizer.sanitize(dto.contentHtml)
        entity.publishedAt = dto.publishedAt
        entity.tags = dto.tags.toMutableList()
        entity.coverImage = dto.coverImage?.toEntity()
        val saved = postRepo.save(entity).toDto()
        revalidation.revalidate("posts", "post-${dto.slug}")
        return saved
    }

    fun deletePost(id: String) {
        val entity = postRepo.findById(id).orElseThrow { NotFoundException("No post with id '$id'") }
        postRepo.delete(entity)
        revalidation.revalidate("posts", "post-${entity.slug}")
    }
}
