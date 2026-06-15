package com.google.ai.edge.gallery.storybox.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.storybox.data.db.DailyUsageEntity
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.repository.DailyUsageRepository
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StoryHomeViewModel
@Inject
constructor(
  storyRepository: StoryRepository,
  parentSettingsRepository: ParentSettingsRepository,
  dailyUsageRepository: DailyUsageRepository,
) : ViewModel() {
  val stories: StateFlow<List<Story>> =
    storyRepository
      .observeStories()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val settings: StateFlow<ParentSettings> =
    parentSettingsRepository
      .observeSettings()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentSettings())

  val recentUsage: StateFlow<List<DailyUsageEntity>> =
    dailyUsageRepository
      .observeRecentUsage()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
