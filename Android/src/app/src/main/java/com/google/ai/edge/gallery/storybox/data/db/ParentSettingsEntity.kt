package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.ai.edge.gallery.storybox.data.model.AgeRange
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.StoryLanguage

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val childAgeRange: String,
  val defaultLanguage: String,
  val defaultDurationMinutes: Int,
  val contentSafetyLevel: String,
  val disabledThemes: String,
  val blockedWords: String,
  val allowChildFreeInput: Boolean,
  val allowModelDownload: Boolean,
  val allowStoryDeletion: Boolean,
  val dailyLimitMinutes: Int,
  val bedtimeModeEnabled: Boolean,
  val bedtimeStartTime: String,
  val bedtimeEndTime: String,
  val ttsSpeechRate: Float,
  val createdAt: Long,
  val updatedAt: Long,
)

fun ParentSettingsEntity.toParentSettings(): ParentSettings =
  ParentSettings(
    childAgeRange = runCatching { AgeRange.valueOf(childAgeRange) }.getOrDefault(AgeRange.AGE_6_8),
    defaultLanguage =
      runCatching { StoryLanguage.valueOf(defaultLanguage) }.getOrDefault(StoryLanguage.CHINESE),
    defaultDurationMinutes = defaultDurationMinutes,
    contentSafetyLevel = contentSafetyLevel,
    disabledThemes = disabledThemes.split("|").filter { it.isNotBlank() },
    blockedWords = blockedWords.split("|").filter { it.isNotBlank() },
    allowChildFreeInput = allowChildFreeInput,
    allowModelDownload = allowModelDownload,
    allowStoryDeletion = allowStoryDeletion,
    dailyLimitMinutes = dailyLimitMinutes,
    bedtimeModeEnabled = bedtimeModeEnabled,
    bedtimeStartTime = bedtimeStartTime,
    bedtimeEndTime = bedtimeEndTime,
    ttsSpeechRate = ttsSpeechRate,
  )

fun ParentSettings.toEntity(now: Long = System.currentTimeMillis()): ParentSettingsEntity =
  ParentSettingsEntity(
    childAgeRange = childAgeRange.name,
    defaultLanguage = defaultLanguage.name,
    defaultDurationMinutes = defaultDurationMinutes,
    contentSafetyLevel = contentSafetyLevel,
    disabledThemes = disabledThemes.joinToString("|"),
    blockedWords = blockedWords.joinToString("|"),
    allowChildFreeInput = allowChildFreeInput,
    allowModelDownload = allowModelDownload,
    allowStoryDeletion = allowStoryDeletion,
    dailyLimitMinutes = dailyLimitMinutes,
    bedtimeModeEnabled = bedtimeModeEnabled,
    bedtimeStartTime = bedtimeStartTime,
    bedtimeEndTime = bedtimeEndTime,
    ttsSpeechRate = ttsSpeechRate,
    createdAt = now,
    updatedAt = now,
  )

