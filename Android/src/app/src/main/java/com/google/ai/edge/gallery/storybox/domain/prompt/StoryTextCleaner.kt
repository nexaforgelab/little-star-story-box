package com.google.ai.edge.gallery.storybox.domain.prompt

object StoryTextCleaner {
  private val orderedListPrefixRegex = Regex("""^\s*(?:\d+|[一二三四五六七八九十]+)[.、)]\s+""")
  private val headingPrefixRegex = Regex("""^\s{0,3}#{1,6}\s*""")
  private val bulletPrefixRegex = Regex("""^\s{0,3}[-*+•]\s+""")
  private val quotePrefixRegex = Regex("""^\s{0,3}>\s*""")
  private val markdownSymbolRegex = Regex("""[*#`_]+""")
  private val repeatedBlankLineRegex = Regex("""\n{3,}""")
  private val preambleRegex =
    Regex("""^(好的|当然|可以|以下是|下面是|我来|Here is|Sure|Of course).*(故事|story).*[:：]?$""", RegexOption.IGNORE_CASE)

  private val storyLabels =
    listOf(
      "Story in simple English",
      "Bedtime Story",
      "Science Story",
      "English Story",
      "Story",
      "儿童故事",
      "故事正文",
      "正文",
      "故事",
      "中文翻译",
    )

  private val nonStoryLabels =
    listOf(
      "Parent-Child Questions",
      "Parent-child conversation question",
      "Parent-child question",
      "Parent-child practice",
      "What the child can learn",
      "A simple calming exercise",
      "Simple Science Explanation",
      "Three Fun Facts",
      "Sentences to Repeat",
      "Words to Learn",
      "Goodnight Message",
      "Safety Note",
      "Age Range",
      "English Title",
      "Short Summary",
      "Summary",
      "Keywords",
      "Moral",
      "Title",
      "中文标题",
      "亲子提问",
      "生活中的例子",
      "简单解释",
      "趣味知识",
      "科学解释",
      "晚安寄语",
      "安全提示",
      "家长提示",
      "关键词",
      "可学单词",
      "跟读句子",
      "寓意",
      "启示",
      "摘要",
      "标题",
      "拼音",
      "成语",
    )

  private val allLabels = (storyLabels + nonStoryLabels).sortedByDescending { it.length }

  fun cleanForStory(raw: String, titleToRemove: String = ""): String {
    val lines = mutableListOf<String>()
    var skippingNonStoryBlock = false

    raw
      .replace("\r\n", "\n")
      .replace("```", "")
      .lines()
      .forEach { rawLine ->
        if (rawLine.isBlank()) {
          if (!skippingNonStoryBlock && lines.lastOrNull()?.isNotBlank() == true) {
            lines += ""
          }
          return@forEach
        }

        val label = matchingLabel(rawLine)
        if (label != null) {
          val inlineText = textAfterLabel(rawLine, label)
          if (isStoryLabel(label)) {
            skippingNonStoryBlock = false
            cleanNarrationLine(inlineText).takeIf { it.isNotBlank() }?.let { lines += it }
          } else {
            skippingNonStoryBlock = true
          }
          return@forEach
        }

        if (skippingNonStoryBlock) return@forEach

        val cleaned = cleanNarrationLine(rawLine)
        if (cleaned.isBlank() || preambleRegex.matches(cleaned)) return@forEach
        lines += cleaned
      }

    return removeLeadingTitle(lines, titleToRemove)
      .joinToString("\n")
      .replace(repeatedBlankLineRegex, "\n\n")
      .trim()
  }

  fun cleanForSpeech(title: String, content: String): String {
    val cleanTitle = cleanTitle(title, fallback = "")
    val cleanContent = cleanForStory(content, titleToRemove = cleanTitle)
    return listOf(cleanTitle, cleanContent)
      .filter { it.isNotBlank() }
      .joinToString("。\n")
      .replace(Regex("""。{2,}"""), "。")
      .trim()
  }

  fun cleanTitle(raw: String, fallback: String): String {
    val candidates =
      raw
        .lines()
        .mapNotNull { line ->
          val label = matchingLabel(line)
          val candidate =
            when {
              label != null && isTitleLabel(label) -> textAfterLabel(line, label)
              label != null -> ""
              else -> line
            }
          cleanNarrationLine(candidate).takeIf { it.isNotBlank() }
        }
        .filterNot { preambleRegex.matches(it) }
        .filterNot { it.endsWith("。") || it.endsWith("！") || it.endsWith("？") }

    return candidates
      .firstOrNull { it.length in 2..32 }
      ?.trim('《', '》', '"', '“', '”', ' ')
      ?: fallback
  }

  fun cleanShortText(raw: String, maxLength: Int = 120): String {
    return raw
      .lines()
      .mapNotNull { line ->
        val label = matchingLabel(line)
        val candidate = if (label != null) textAfterLabel(line, label) else line
        cleanNarrationLine(candidate).takeIf { it.isNotBlank() }
      }
      .filterNot { preambleRegex.matches(it) }
      .joinToString(" ")
      .trim()
      .take(maxLength)
  }

  fun cleanListItem(raw: String): String = cleanNarrationLine(raw).trim()

  private fun cleanNarrationLine(raw: String): String {
    var line = raw.trim()
    line = quotePrefixRegex.replace(line, "")
    line = headingPrefixRegex.replace(line, "")
    line = bulletPrefixRegex.replace(line, "")
    line = orderedListPrefixRegex.replace(line, "")
    line = line.trim().trim('*', '_', '`', ' ')
    line = markdownSymbolRegex.replace(line, "")
    return line.replace(Regex("""\s+"""), " ").trim()
  }

  private fun matchingLabel(raw: String): String? {
    val line = normalizeLabelCandidate(raw)
    return allLabels.firstOrNull { label ->
      line.equals(label, ignoreCase = true) ||
        line.startsWith("$label:", ignoreCase = true) ||
        line.startsWith("$label：", ignoreCase = true)
    }
  }

  private fun textAfterLabel(raw: String, label: String): String {
    val line = normalizeLabelCandidate(raw)
    val afterLabel = line.drop(label.length).trimStart()
    return if (afterLabel.startsWith(":") || afterLabel.startsWith("：")) {
      afterLabel.drop(1).trim()
    } else {
      ""
    }
  }

  private fun normalizeLabelCandidate(raw: String): String {
    var line = raw.trim().trim('*', '_', '`', ' ')
    line = quotePrefixRegex.replace(line, "")
    line = headingPrefixRegex.replace(line, "")
    line = orderedListPrefixRegex.replace(line, "")
    return line.trim().trim('*', '_', '`', ' ')
  }

  private fun isStoryLabel(label: String): Boolean =
    storyLabels.any { it.equals(label, ignoreCase = true) }

  private fun isTitleLabel(label: String): Boolean =
    listOf("Title", "English Title", "中文标题", "标题", "成语").any {
      it.equals(label, ignoreCase = true)
    }

  private fun removeLeadingTitle(lines: List<String>, titleToRemove: String): List<String> {
    if (titleToRemove.isBlank()) return lines.dropWhile { it.isBlank() }.dropLastBlankLines()
    val normalizedTitle = normalizeForCompare(titleToRemove)
    return lines
      .dropWhile { it.isBlank() }
      .dropWhile { normalizeForCompare(it) == normalizedTitle }
      .dropLastBlankLines()
  }

  private fun List<String>.dropLastBlankLines(): List<String> {
    var end = size
    while (end > 0 && this[end - 1].isBlank()) {
      end -= 1
    }
    return take(end)
  }

  private fun normalizeForCompare(value: String): String =
    value.replace(Regex("""[《》"'“”\s。！？!?:：#*`_]"""), "")
}
