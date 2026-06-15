package com.google.ai.edge.gallery.storybox.domain.usecase

import com.google.ai.edge.gallery.storybox.data.model.Story
import com.google.ai.edge.gallery.storybox.data.repository.StoryRepository
import javax.inject.Inject

class SaveStoryUseCase @Inject constructor(private val repository: StoryRepository) {
  suspend operator fun invoke(story: Story) = repository.saveStory(story)
}

