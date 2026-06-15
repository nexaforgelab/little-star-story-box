package com.google.ai.edge.gallery.storybox.domain.usecase

import com.google.ai.edge.gallery.storybox.data.model.GeneratedStory
import com.google.ai.edge.gallery.storybox.data.model.StoryGenerationRequest
import javax.inject.Inject

class RegenerateStoryUseCase @Inject constructor(private val generateStoryUseCase: GenerateStoryUseCase) {
  suspend operator fun invoke(
    request: StoryGenerationRequest,
    context: com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel,
    model: com.google.ai.edge.gallery.data.Model?,
  ): Result<GeneratedStory> = generateStoryUseCase(request, context, model)
}

