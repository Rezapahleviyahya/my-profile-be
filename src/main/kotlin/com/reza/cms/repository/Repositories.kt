package com.reza.cms.repository

import com.reza.cms.domain.BlogPostEntity
import com.reza.cms.domain.ExperienceEntity
import com.reza.cms.domain.ProfileEntity
import com.reza.cms.domain.ProjectEntity
import com.reza.cms.domain.SkillEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ProfileRepository : JpaRepository<ProfileEntity, String>

interface ProjectRepository : JpaRepository<ProjectEntity, String> {
    fun findBySlug(slug: String): ProjectEntity?
    fun existsBySlug(slug: String): Boolean
}

interface ExperienceRepository : JpaRepository<ExperienceEntity, String>

interface SkillRepository : JpaRepository<SkillEntity, String>

interface BlogPostRepository : JpaRepository<BlogPostEntity, String> {
    fun findBySlug(slug: String): BlogPostEntity?
    fun existsBySlug(slug: String): Boolean
}
