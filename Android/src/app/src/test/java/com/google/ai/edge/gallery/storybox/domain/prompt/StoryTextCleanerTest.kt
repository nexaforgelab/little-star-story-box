package com.google.ai.edge.gallery.storybox.domain.prompt

import com.google.ai.edge.gallery.storybox.data.model.AgeRange
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import com.google.ai.edge.gallery.storybox.data.model.StoryLanguage
import com.google.ai.edge.gallery.storybox.data.model.StoryTone
import com.google.ai.edge.gallery.storybox.data.model.StoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoryTextCleanerTest {
  @Test
  fun parse_removesMarkdownSectionsAndNumberingFromStoryContent() {
    val raw =
      """
      # Title:
      **月亮船**

      ## Summary:
      这是一个睡前故事。

      ### Story:
      1. 小兔子抱着小枕头坐在窗边。
      2. 星星没有大声说话，只轻轻照亮小路。
      * 它学会了慢慢呼吸。

      ### Parent-Child Questions:
      1. 你喜欢哪里？

      ### Keywords:
      睡觉, 星星
      """.trimIndent()

    val story = StoryPrompts.parse(raw, request())

    assertEquals("月亮船", story.title)
    assertEquals(
      "小兔子抱着小枕头坐在窗边。\n星星没有大声说话，只轻轻照亮小路。\n它学会了慢慢呼吸。",
      story.content,
    )
    assertFalse(story.content.contains("#"))
    assertFalse(story.content.contains("*"))
    assertFalse(story.content.contains("1."))
    assertFalse(story.content.contains("Parent-Child"))
    assertFalse(story.content.contains("Keywords"))
  }

  @Test
  fun cleanForSpeech_removesLegacyMarkupBeforeReading() {
    val speech =
      StoryTextCleaner.cleanForSpeech(
        title = "## **月亮船**",
        content =
          """
          ### Story:
          1. 小兔子闭上眼睛。
          2. 月亮把银色的小被子盖在云朵身上。

          ### Parent-Child Questions:
          1. 你今天开心吗？
          """.trimIndent(),
      )

    assertTrue(speech.startsWith("月亮船"))
    assertFalse(speech.contains("#"))
    assertFalse(speech.contains("*"))
    assertFalse(speech.contains("1."))
    assertFalse(speech.contains("Parent-Child"))
    assertFalse(speech.contains("你今天开心吗"))
  }

  @Test
  fun buildPrompt_disallowsMarkdownAndNumberedLists() {
    val prompt = StoryPrompts.build(request())

    assertTrue(prompt.contains("Do not use Markdown"))
    assertTrue(prompt.contains("numbered lists"))
    assertFalse(prompt.contains("1. Title"))
    assertFalse(prompt.contains("Parent-Child Questions:"))
  }

  private fun request() =
    StoryGenerationRequest(
      ageRange = AgeRange.AGE_6_8,
      storyType = StoryType.BEDTIME,
      theme = "睡前放松",
      protagonist = "小兔子",
      language = StoryLanguage.CHINESE,
      durationMinutes = 3,
      tone = StoryTone.CALM,
    )
}
