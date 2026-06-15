package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.ai.edge.gallery.storybox.data.model.Story

@Entity(tableName = "stories")
data class StoryEntity(
  @PrimaryKey val id: String,
  val title: String,
  val summary: String,
  val content: String,
  val ageRange: String,
  val storyType: String,
  val theme: String,
  val protagonist: String,
  val language: String,
  val durationMinutes: Int,
  val moral: String,
  val interactionQuestions: String,
  val keywords: String,
  val modelName: String,
  val safetyLevel: String,
  val isFavorite: Boolean,
  val playCount: Int,
  val lastPlayedAt: Long?,
  val createdAt: Long,
  val updatedAt: Long,
)

fun StoryEntity.toStory(): Story =
  Story(
    id = id,
    title = title,
    summary = summary,
    content = content,
    ageRange = ageRange,
    storyType = storyType,
    theme = theme,
    protagonist = protagonist,
    language = language,
    durationMinutes = durationMinutes,
    moral = moral,
    interactionQuestions = interactionQuestions.split("|").filter { it.isNotBlank() },
    keywords = keywords.split("|").filter { it.isNotBlank() },
    modelName = modelName,
    safetyLevel = safetyLevel,
    isFavorite = isFavorite,
    playCount = playCount,
    lastPlayedAt = lastPlayedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )

fun Story.toEntity(): StoryEntity =
  StoryEntity(
    id = id,
    title = title,
    summary = summary,
    content = content,
    ageRange = ageRange,
    storyType = storyType,
    theme = theme,
    protagonist = protagonist,
    language = language,
    durationMinutes = durationMinutes,
    moral = moral,
    interactionQuestions = interactionQuestions.joinToString("|"),
    keywords = keywords.joinToString("|"),
    modelName = modelName,
    safetyLevel = safetyLevel,
    isFavorite = isFavorite,
    playCount = playCount,
    lastPlayedAt = lastPlayedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )

