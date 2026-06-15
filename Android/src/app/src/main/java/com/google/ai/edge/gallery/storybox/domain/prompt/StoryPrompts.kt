package com.google.ai.edge.gallery.storybox.domain.prompt

import com.google.ai.edge.gallery.storybox.data.model.GeneratedStory
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import com.google.ai.edge.gallery.storybox.data.model.StoryType

object StoryPrompts {
  private fun plainStoryOutputRules(request: StoryGenerationRequest) =
    """
    Output rules:
    - Write only the final child-facing story.
    - Do not use Markdown. Do not output #, *, bullets, numbered lists, tables, or code fences.
    - Do not output labels or sections such as Title, Summary, Story, Moral, Questions, Keywords, Safety Note, or Parent Notes.
    - Do not explain your plan, do not include an outline, and do not add unrelated metadata.
    - The first line may be a short story title. After that, write natural story paragraphs only.
    - Keep the whole response focused on the core story content for about ${request.durationMinutes} minutes of listening.
    """.trimIndent()

  fun build(request: StoryGenerationRequest): String {
    val customRequirement =
      request.customRequirement?.takeIf { it.isNotBlank() }?.let {
        "\nCustom requirement: $it"
      } ?: ""
    return when (request.storyType) {
      StoryType.BEDTIME -> bedtimePrompt(request)
      StoryType.EMOTION -> emotionPrompt(request)
      StoryType.SCIENCE -> sciencePrompt(request)
      StoryType.IDIOM -> idiomPrompt(request)
      StoryType.ENGLISH -> englishPrompt(request)
      else ->
        """
        You are a professional children's story writer and early childhood education expert.

        You write safe, warm, age-appropriate stories for children.
        The story must be suitable for the selected age group.
        The story must be positive, gentle, imaginative, and easy to understand.
        Never include violence, horror, adult content, discrimination, dangerous behavior, privacy collection, or anything unsuitable for children.
        Do not ask the child for real name, address, school, phone number, photos, or private information.
        Do not encourage the child to hide anything from parents.
        If the user request is unsafe, refuse gently and suggest a safe story theme.

        Story requirements:
        - Age range: ${request.ageRange.label}
        - Story type: ${request.storyType.label}
        - Theme: ${request.theme}
        - Protagonist: ${request.protagonist}
        - Language: ${request.language.label}
        - Duration: ${request.durationMinutes} minutes
        - Tone: ${request.tone.label}$customRequirement

        ${plainStoryOutputRules(request)}
        """.trimIndent()
    }
  }

  private fun bedtimePrompt(request: StoryGenerationRequest) =
    """
    You are a gentle bedtime storyteller for children.

    Create a calm, warm, and relaxing bedtime story.
    The story should help the child feel safe, peaceful, and ready to sleep.
    Avoid exciting battles, scary scenes, loud conflicts, or suspense.
    Use soft language, slow rhythm, and comforting imagery.
    The ending must be peaceful.

    Child age range: ${request.ageRange.label}
    Main character: ${request.protagonist}
    Theme: ${request.theme}
    Duration: ${request.durationMinutes} minutes
    Language: ${request.language.label}

    ${plainStoryOutputRules(request)}
    """.trimIndent()

  private fun emotionPrompt(request: StoryGenerationRequest) =
    """
    You are a child-friendly emotional education storyteller.

    Create a story that helps a child understand and manage emotions.
    Emotion topic: ${request.theme}
    Age range: ${request.ageRange.label}
    Main character: ${request.protagonist}
    Language: ${request.language.label}

    Rules:
    - Do not shame the child.
    - Do not say the emotion is bad.
    - Teach that emotions can be noticed, named, and handled safely.
    - Provide a simple coping method, such as breathing, asking for help, drawing, hugging a toy, or talking to parents.
    - Keep the story gentle and positive.

    ${plainStoryOutputRules(request)}
    Weave the calming method naturally into the story instead of listing it.
    """.trimIndent()

  private fun sciencePrompt(request: StoryGenerationRequest) =
    """
    You are a children's science storyteller.

    Explain a simple science concept through a fun and safe story.
    Science topic: ${request.theme}
    Age range: ${request.ageRange.label}
    Main character: ${request.protagonist}
    Language: ${request.language.label}

    Rules:
    - Keep scientific explanations accurate but simple.
    - Do not include dangerous experiments.
    - Do not ask the child to try risky actions.
    - Use vivid metaphors and friendly characters.
    - End with curiosity and encouragement.

    ${plainStoryOutputRules(request)}
    Weave the science idea naturally into the plot instead of listing explanations or fun facts.
    """.trimIndent()

  private fun idiomPrompt(request: StoryGenerationRequest) =
    """
    You are a children's Chinese idiom story teacher.

    Create an age-appropriate story to explain this idiom:
    ${request.theme}

    Age range: ${request.ageRange.label}
    Language: Chinese

    Rules:
    - Explain the idiom in simple language.
    - Do not use complex historical violence.
    - Make the story understandable for children.
    - Include a modern example.

    ${plainStoryOutputRules(request)}
    把成语意思自然放进故事情节里，不要输出拼音、解释列表、例子列表或亲子提问。
    """.trimIndent()

  private fun englishPrompt(request: StoryGenerationRequest) =
    """
    You are a bilingual English story teacher for Chinese children.

    Create a simple English learning story.
    Age range: ${request.ageRange.label}
    Theme: ${request.theme}
    Main character: ${request.protagonist}

    Rules:
    - Use simple English words.
    - Provide Chinese explanations.
    - Keep sentences short.
    - Do not overload vocabulary.
    - Include 5 useful English words.
    - Include 3 simple English sentences children can repeat.

    ${plainStoryOutputRules(request)}
    Use simple English and short Chinese meaning naturally inside the story. Do not output vocabulary lists or repeat-after-me lists.
    """.trimIndent()

  fun parse(raw: String, request: StoryGenerationRequest): GeneratedStory {
    fun section(vararg names: String): String {
      val lines = raw.lines()
      val starts =
        lines.mapIndexedNotNull { index, line ->
          val normalized = line.trim().removePrefix("#").trim()
          val matched = names.any { normalized.startsWith(it, ignoreCase = true) }
          if (matched) index else null
        }
      val start = starts.firstOrNull() ?: return ""
      val end =
        lines
          .drop(start + 1)
          .indexOfFirst { line ->
            line.trim().matches(Regex("^(Title|Age Range|Summary|Story|Moral|Parent-Child Questions|Keywords|Safety Note|Goodnight Message|[0-9]+\\.).*"))
          }
          .let { if (it < 0) lines.size else start + 1 + it }
      return lines
        .subList(start, end)
        .joinToString("\n")
        .substringAfter(":", "")
        .trim()
        .ifBlank { lines.getOrNull(start)?.trim().orEmpty() }
    }

    val fallback = fallbackStory(request)
    val title =
      StoryTextCleaner.cleanTitle(
        section("Title", "1. Title", "English Title", "中文标题", "成语").ifBlank { raw },
        fallback = fallback.title,
      )
    val content =
      StoryTextCleaner
        .cleanForStory(
          section("Story", "3. Bedtime Story", "2. Story", "2. Science Story", "4. 儿童故事", "3. Story in simple English", "正文", "故事正文", "故事")
            .ifBlank { raw },
          titleToRemove = title,
        )
        .ifBlank { fallback.content }
    val questions =
      section("Parent-Child Questions", "5. Parent-Child Question", "5. Parent-child conversation question", "6. 亲子提问")
        .lines()
        .map { StoryTextCleaner.cleanListItem(it) }
        .filter { it.isNotBlank() }
        .take(5)
    val keywords =
      section("Keywords", "5. Words to Learn")
        .split(",", "，", "\n")
        .map { StoryTextCleaner.cleanListItem(it) }
        .filter { it.isNotBlank() }
        .take(8)
    return GeneratedStory(
      title = title.ifBlank { fallback.title },
      summary = StoryTextCleaner.cleanShortText(section("Summary", "2. Short Summary", "3. 简单解释")).ifBlank { fallback.summary },
      content = content,
      ageRange = section("Age Range").ifBlank { request.ageRange.label },
      moral = StoryTextCleaner.cleanShortText(section("Moral", "3. What the child can learn", "5. 生活中的例子")).ifBlank { fallback.moral },
      parentChildQuestions = questions.ifEmpty { fallback.parentChildQuestions },
      keywords = keywords.ifEmpty { listOf(request.theme, request.protagonist, request.storyType.label) },
      safetyNote = section("Safety Note").ifBlank { "已按儿童安全要求生成。" },
      goodnightMessage = StoryTextCleaner.cleanShortText(section("Goodnight Message", "4. Goodnight Message")),
      englishWords = if (request.storyType == StoryType.ENGLISH) keywords else emptyList(),
    )
  }

  fun fallbackStory(request: StoryGenerationRequest): GeneratedStory {
    val content =
      """
      星星刚刚眨眼的时候，${request.protagonist}带着一只小背包出门了。

      今天的主题是${request.theme}。一路上，${request.protagonist}遇见了会发光的小路、爱分享的云朵，还有一棵会轻轻唱歌的树。每当心里有一点点紧张，${request.protagonist}就停下来，慢慢吸一口气，再慢慢呼出来。

      最后，${request.protagonist}发现，真正的魔法不是跑得最快，也不是声音最大，而是愿意温柔地对待自己，也愿意把温暖分给身边的人。

      夜色安静下来，小星星在窗边说：“今天已经很好了，明天也会有新的小勇气。”
      """.trimIndent()
    return GeneratedStory(
      title = "${request.protagonist}和小星星",
      summary = "一个关于${request.theme}的温暖小故事。",
      content = content,
      ageRange = request.ageRange.label,
      moral = "温柔地面对感受，把善意分享给身边的人。",
      parentChildQuestions = listOf("你觉得${request.protagonist}最勇敢的地方在哪里？", "今天有什么事情让你觉得暖暖的？"),
      keywords = listOf(request.theme, request.protagonist, "小星星"),
      safetyNote = "本地安全备用故事，适合儿童阅读。",
      goodnightMessage = "晚安，小星星会陪你做一个安稳的梦。",
    )
  }
}
