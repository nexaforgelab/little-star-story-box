package com.google.ai.edge.gallery.storybox.domain.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.google.ai.edge.gallery.storybox.domain.prompt.StoryTextCleaner
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class StoryTtsManager @Inject constructor(@ApplicationContext context: Context) :
  TextToSpeech.OnInitListener {
  private val _ready = MutableStateFlow(false)
  val ready = _ready.asStateFlow()
  private val _speaking = MutableStateFlow(false)
  val speaking = _speaking.asStateFlow()
  private var tts: TextToSpeech? = null
  private var pendingInitStatus: Int? = null
  private var lastText: String = ""
  private var speechRate = 0.9f

  init {
    val engine = TextToSpeech(context.applicationContext, this)
    tts = engine
    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _speaking.value = true
        }

        override fun onDone(utteranceId: String?) {
          _speaking.value = false
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          _speaking.value = false
        }
      }
    )
    pendingInitStatus?.let { status ->
      pendingInitStatus = null
      applyInitStatus(status)
    }
  }

  override fun onInit(status: Int) {
    if (tts == null) {
      pendingInitStatus = status
      return
    }
    applyInitStatus(status)
  }

  private fun applyInitStatus(status: Int) {
    _ready.value = status == TextToSpeech.SUCCESS
    if (_ready.value) {
      tts?.language = Locale.CHINA
      tts?.setSpeechRate(speechRate)
    }
  }

  fun speak(title: String, content: String, rate: Float = speechRate) {
    if (!_ready.value) return
    speechRate = rate.coerceIn(0.5f, 1.5f)
    tts?.setSpeechRate(speechRate)
    lastText = StoryTextCleaner.cleanForSpeech(title, content)
    tts?.speak(lastText, TextToSpeech.QUEUE_FLUSH, null, "storybox_story")
  }

  fun stop() {
    tts?.stop()
    _speaking.value = false
  }

  fun replay() {
    if (lastText.isNotBlank() && _ready.value) {
      tts?.speak(lastText, TextToSpeech.QUEUE_FLUSH, null, "storybox_story_replay")
    }
  }

  fun setSpeechRate(rate: Float) {
    speechRate = rate.coerceIn(0.5f, 1.5f)
    tts?.setSpeechRate(speechRate)
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
