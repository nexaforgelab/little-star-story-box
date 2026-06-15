package com.google.ai.edge.gallery.storybox.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.storybox.data.db.DailyUsageEntity
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.repository.DailyUsageRepository
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import com.google.ai.edge.gallery.storybox.domain.tts.StoryTtsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class StoryPlayerViewModel
@Inject
constructor(
  private val storyRepository: StoryRepository,
  private val ttsManager: StoryTtsManager,
  private val parentSettingsRepository: ParentSettingsRepository,
  private val dailyUsageRepository: DailyUsageRepository,
) : ViewModel() {
  val ttsReady: StateFlow<Boolean> =
    ttsManager.ready.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
  val speaking: StateFlow<Boolean> =
    ttsManager.speaking.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
  val settings: StateFlow<ParentSettings> =
    parentSettingsRepository
      .observeSettings()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentSettings())
  val recentUsage: StateFlow<List<DailyUsageEntity>> =
    dailyUsageRepository
      .observeRecentUsage()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _message = MutableStateFlow("")
  val message = _message.asStateFlow()

  private var sleepTimerJob: Job? = null

  fun speak(story: Story, rate: Float) {
    viewModelScope.launch {
      val settings = parentSettingsRepository.getSettings()
      val usage = dailyUsageRepository.getTodayUsage()
      val usedMinutes = usage?.listeningMinutes ?: 0
      val remainingMinutes = settings.dailyLimitMinutes - usedMinutes
      if (remainingMinutes <= 0) {
        _message.value = "今天的收听时间已经用完，请明天再听。"
        return@launch
      }
      if (story.durationMinutes > remainingMinutes) {
        _message.value = "今天还剩 $remainingMinutes 分钟，请选择更短的故事。"
        return@launch
      }
      _message.value = ""
      ttsManager.speak(story.title, story.content, rate)
      storyRepository.markPlayed(story.id)
    }
  }

  fun stop() {
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    ttsManager.stop()
  }

  fun replay() = ttsManager.replay()

  fun setSpeechRate(rate: Float) = ttsManager.setSpeechRate(rate)

  fun setSleepTimer(label: String) {
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    val minutes =
      when (label) {
        "5 分钟" -> 5
        "10 分钟" -> 10
        "15 分钟" -> 15
        else -> null
      }
    if (minutes != null) {
      sleepTimerJob =
        viewModelScope.launch {
          delay(minutes * 60_000L)
          ttsManager.stop()
        }
    }
  }

  fun toggleFavorite(story: Story) {
    viewModelScope.launch { storyRepository.setFavorite(story.id, !story.isFavorite) }
  }

  fun clearMessage() {
    _message.value = ""
  }
}
