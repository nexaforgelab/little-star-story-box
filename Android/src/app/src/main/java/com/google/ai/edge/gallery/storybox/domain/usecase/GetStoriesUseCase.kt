package com.google.ai.edge.gallery.storybox.domain.usecase

import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import javax.inject.Inject

class GetStoriesUseCase @Inject constructor(private val repository: StoryRepository) {
  operator fun invoke() = repository.observeStories()
}

