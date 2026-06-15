package com.google.ai.edge.gallery.storybox.domain.safety

object ChildSafetyFilter {
  private val unsafeTerms =
    listOf(
      "血腥",
      "杀",
      "自杀",
      "自残",
      "色情",
      "成人",
      "毒品",
      "吸毒",
      "抽烟",
      "喝酒",
      "仇恨",
      "歧视",
      "恐怖",
      "鬼",
      "绑架",
      "离家出走",
      "陌生人见面",
      "银行卡",
      "投资",
      "偏方",
      "真实姓名",
      "家庭地址",
      "电话号码",
      "学校名字",
      "照片",
      "炸药",
      "武器",
    )

  fun containsUnsafeInput(text: String): Boolean {
    val normalized = text.lowercase()
    return unsafeTerms.any { normalized.contains(it.lowercase()) }
  }

  fun sanitizeUserInput(text: String): String {
    var result = text.trim()
    unsafeTerms.forEach { term -> result = result.replace(term, "温暖的主题", ignoreCase = true) }
    return result.take(300)
  }

  fun validateGeneratedStory(story: String): SafetyResult {
    val reasons =
      unsafeTerms
        .filter { story.contains(it, ignoreCase = true) }
        .map { "包含不适合儿童的词语：$it" }
    return SafetyResult(isSafe = reasons.isEmpty(), reasons = reasons)
  }
}

