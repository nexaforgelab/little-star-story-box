package com.google.ai.edge.gallery.storybox.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class StoryLibraryViewModel
@Inject
constructor(
  private val storyRepository: StoryRepository,
  parentSettingsRepository: ParentSettingsRepository,
) :
  ViewModel() {
  val stories: StateFlow<List<Story>> =
    storyRepository
      .observeStories()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val favorites: StateFlow<List<Story>> =
    storyRepository
      .observeFavoriteStories()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val settings: StateFlow<ParentSettings> =
    parentSettingsRepository
      .observeSettings()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentSettings())

  private val _message = MutableStateFlow("")
  val message = _message.asStateFlow()

  fun toggleFavorite(story: Story) {
    viewModelScope.launch { storyRepository.setFavorite(story.id, !story.isFavorite) }
  }

  fun deleteStory(story: Story) {
    if (!settings.value.allowStoryDeletion) {
      _message.value = "家长设置已关闭故事删除。"
      return
    }
    viewModelScope.launch { storyRepository.deleteStory(story.id) }
  }

  fun clearMessage() {
    _message.value = ""
  }
}
