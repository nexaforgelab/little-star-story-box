package com.google.ai.edge.gallery.storybox.domain.usecase

import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.storybox.data.model.GeneratedStory
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import com.google.ai.edge.gallery.storybox.domain.service.GalleryStoryAiService
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import javax.inject.Inject

class GenerateStoryUseCase
@Inject
constructor(private val storyAiService: GalleryStoryAiService) {
  suspend operator fun invoke(
    request: StoryGenerationRequest,
    modelManagerViewModel: ModelManagerViewModel,
    model: Model?,
  ): Result<GeneratedStory> =
    storyAiService.generateStory(
      request = request,
      modelManagerViewModel = modelManagerViewModel,
      model = model,
    )
}

