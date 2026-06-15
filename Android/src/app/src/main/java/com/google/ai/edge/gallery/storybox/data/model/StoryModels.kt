package com.google.ai.edge.gallery.storybox.data.model

import java.util.UUID

enum class AgeRange(val label: String) {
  AGE_3_5("3-5 岁"),
  AGE_6_8("6-8 岁"),
  AGE_9_12("9-12 岁"),
}

enum class StoryType(val label: String) {
  BEDTIME("睡前故事"),
  ADVENTURE("冒险故事"),
  ANIMAL("动物故事"),
  FAIRY_TALE("童话故事"),
  SCIENCE("科普故事"),
  IDIOM("成语故事"),
  EMOTION("情绪安抚故事"),
  ENGLISH("英语启蒙故事"),
  PARENT_CHILD("亲子共读故事"),
  CUSTOM("自定义故事"),
}

enum class StoryLanguage(val label: String) {
  CHINESE("中文"),
  ENGLISH("英文"),
  BILINGUAL("中英双语"),
}

enum class StoryTone(val label: String) {
  GENTLE("温柔"),
  FUNNY("有趣"),
  MAGICAL("奇幻"),
  CALM("安静"),
  ENCOURAGING("鼓励"),
  EDUCATIONAL("科普"),
}

data class StoryGenerationRequest(
  val ageRange: AgeRange,
  val storyType: StoryType,
  val theme: String,
  val protagonist: String,
  val language: StoryLanguage,
  val durationMinutes: Int,
  val tone: StoryTone,
  val customRequirement: String? = null,
)

data class GeneratedStory(
  val title: String,
  val summary: String,
  val content: String,
  val ageRange: String,
  val moral: String,
  val parentChildQuestions: List<String>,
  val keywords: List<String>,
  val safetyNote: String,
  val goodnightMessage: String = "",
  val englishWords: List<String> = emptyList(),
)

data class Story(
  val id: String = UUID.randomUUID().toString(),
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
  val interactionQuestions: List<String>,
  val keywords: List<String>,
  val modelName: String,
  val safetyLevel: String,
  val isFavorite: Boolean,
  val playCount: Int,
  val lastPlayedAt: Long?,
  val createdAt: Long,
  val updatedAt: Long,
)

data class ParentSettings(
  val childAgeRange: AgeRange = AgeRange.AGE_6_8,
  val defaultLanguage: StoryLanguage = StoryLanguage.CHINESE,
  val defaultDurationMinutes: Int = 3,
  val contentSafetyLevel: String = "严格",
  val disabledThemes: List<String> = emptyList(),
  val blockedWords: List<String> = emptyList(),
  val allowChildFreeInput: Boolean = false,
  val allowModelDownload: Boolean = true,
  val allowStoryDeletion: Boolean = true,
  val dailyLimitMinutes: Int = 30,
  val bedtimeModeEnabled: Boolean = true,
  val bedtimeStartTime: String = "20:30",
  val bedtimeEndTime: String = "22:00",
  val ttsSpeechRate: Float = 0.9f,
)

fun GeneratedStory.toStory(
  request: StoryGenerationRequest,
  modelName: String,
  safetyLevel: String = "儿童安全",
): Story {
  val now = System.currentTimeMillis()
  return Story(
    title = title,
    summary = summary,
    content = content,
    ageRange = ageRange.ifBlank { request.ageRange.label },
    storyType = request.storyType.label,
    theme = request.theme,
    protagonist = request.protagonist,
    language = request.language.label,
    durationMinutes = request.durationMinutes,
    moral = moral,
    interactionQuestions = parentChildQuestions,
    keywords = keywords,
    modelName = modelName,
    safetyLevel = safetyLevel,
    isFavorite = false,
    playCount = 0,
    lastPlayedAt = null,
    createdAt = now,
    updatedAt = now,
  )
}

