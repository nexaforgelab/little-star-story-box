package com.google.ai.edge.gallery.storybox.domain.safety

data class SafetyResult(
  val isSafe: Boolean,
  val reasons: List<String> = emptyList(),
) {
  val message: String
    get() =
      if (isSafe) {
        "内容安全"
      } else {
        reasons.joinToString("；").ifBlank { "这个主题不太适合小朋友，我们换一个更温暖的故事吧。" }
      }
}

