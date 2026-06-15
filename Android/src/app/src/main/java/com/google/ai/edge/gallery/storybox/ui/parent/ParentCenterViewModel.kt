package com.google.ai.edge.gallery.storybox.ui.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.storybox.data.db.DailyUsageEntity
import com.google.ai.edge.gallery.storybox.data.db.ListeningHistoryEntity
import com.google.ai.edge.gallery.storybox.data.model.AgeRange
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.model.StoryLanguage
import com.google.ai.edge.gallery.storybox.data.repository.DailyUsageRepository
import com.google.ai.edge.gallery.storybox.data.repository.ListeningHistoryRepository
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ParentCenterViewModel
@Inject
constructor(
  private val parentSettingsRepository: ParentSettingsRepository,
  private val storyRepository: StoryRepository,
  private val listeningHistoryRepository: ListeningHistoryRepository,
  private val dailyUsageRepository: DailyUsageRepository,
) : ViewModel() {
  val settings: StateFlow<ParentSettings> =
    parentSettingsRepository
      .observeSettings()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentSettings())

  val stories: StateFlow<List<Story>> =
    storyRepository
      .observeStories()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val listeningHistory: StateFlow<List<ListeningHistoryEntity>> =
    listeningHistoryRepository
      .observeHistory()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val recentUsage: StateFlow<List<DailyUsageEntity>> =
    dailyUsageRepository
      .observeRecentUsage()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun updateAgeRange(ageRange: AgeRange) = update { it.copy(childAgeRange = ageRange) }

  fun updateLanguage(language: StoryLanguage) = update { it.copy(defaultLanguage = language) }

  fun updateDuration(duration: Int) = update { it.copy(defaultDurationMinutes = duration) }

  fun updateSafetyLevel(level: String) = update { it.copy(contentSafetyLevel = level) }

  fun updateFreeInput(allowed: Boolean) = update { it.copy(allowChildFreeInput = allowed) }

  fun updateModelDownloadAllowed(allowed: Boolean) = update { it.copy(allowModelDownload = allowed) }

  fun updateDeletionAllowed(allowed: Boolean) = update { it.copy(allowStoryDeletion = allowed) }

  fun updateDailyLimit(minutes: Int) = update { it.copy(dailyLimitMinutes = minutes) }

  fun updateBedtimeMode(enabled: Boolean) = update { it.copy(bedtimeModeEnabled = enabled) }

  fun updateBedtimeStartTime(value: String) = update { it.copy(bedtimeStartTime = value.take(5)) }

  fun updateBedtimeEndTime(value: String) = update { it.copy(bedtimeEndTime = value.take(5)) }

  fun updateSpeechRate(rate: Float) = update { it.copy(ttsSpeechRate = rate) }

  fun addBlockedWord(word: String) {
    val clean = word.trim()
    if (clean.isBlank()) return
    update { it.copy(blockedWords = (it.blockedWords + clean).distinct()) }
  }

  fun removeBlockedWord(word: String) = update { it.copy(blockedWords = it.blockedWords - word) }

  fun addDisabledTheme(theme: String) {
    val clean = theme.trim()
    if (clean.isBlank()) return
    update { it.copy(disabledThemes = (it.disabledThemes + clean).distinct()) }
  }

  fun removeDisabledTheme(theme: String) =
    update { it.copy(disabledThemes = it.disabledThemes - theme) }

  fun clearLocalData() {
    viewModelScope.launch {
      storyRepository.clearStories()
      listeningHistoryRepository.clear()
      dailyUsageRepository.clear()
    }
  }

  private fun update(transform: (ParentSettings) -> ParentSettings) {
    viewModelScope.launch {
      parentSettingsRepository.updateSettings(transform(settings.value))
    }
  }
}
