package com.reza.cms.service

import com.reza.cms.domain.BlogPostEntity
import com.reza.cms.domain.ExperienceEntity
import com.reza.cms.domain.ImageRef
import com.reza.cms.domain.Link
import com.reza.cms.domain.ProfileEntity
import com.reza.cms.domain.ProjectEntity
import com.reza.cms.domain.SkillEntity
import com.reza.cms.domain.Social
import com.reza.cms.dto.BlogPostDto
import com.reza.cms.dto.ExperienceDto
import com.reza.cms.dto.ImageRefDto
import com.reza.cms.dto.LinkDto
import com.reza.cms.dto.ProfileDto
import com.reza.cms.dto.ProjectDto
import com.reza.cms.dto.SkillDto
import com.reza.cms.dto.SocialDto

/**
 * Pure entity <-> DTO mappers. Kept separate from the services so the mapping
 * is easy to unit-test and reuse (REST + MCP).
 */

fun ImageRef.toDto() = ImageRefDto(src = src, alt = alt, width = width, height = height)
fun ImageRefDto.toEntity() = ImageRef(src = src, alt = alt, width = width, height = height)

fun Link.toDto() = LinkDto(label = label, url = url)
fun LinkDto.toEntity() = Link(label = label, url = url)

fun Social.toDto() = SocialDto(platform = platform, label = label, url = url)
fun SocialDto.toEntity() = Social(platform = platform, label = label, url = url)

fun ProfileEntity.toDto() = ProfileDto(
    name = name,
    headline = headline,
    bio = bio,
    email = email,
    socials = socials.map { it.toDto() },
    resumeUrl = resumeUrl,
)

fun ProjectEntity.toDto() = ProjectDto(
    id = id,
    slug = slug,
    title = title,
    summary = summary,
    description = description,
    tags = tags.toList(),
    links = links.map { it.toDto() },
    coverImage = coverImage?.takeIf { it.src.isNotBlank() }?.toDto(),
    featured = featured,
)

fun ExperienceEntity.toDto() = ExperienceDto(
    id = id,
    role = role,
    company = company,
    startDate = startDate,
    endDate = endDate,
    location = location,
    description = description,
    highlights = highlights.toList(),
)

fun SkillEntity.toDto() = SkillDto(
    id = id,
    name = name,
    category = category,
    level = level,
)

fun BlogPostEntity.toDto() = BlogPostDto(
    id = id,
    slug = slug,
    title = title,
    excerpt = excerpt,
    contentHtml = contentHtml,
    publishedAt = publishedAt,
    tags = tags.toList(),
    coverImage = coverImage?.takeIf { it.src.isNotBlank() }?.toDto(),
)
