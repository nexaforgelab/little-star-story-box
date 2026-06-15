package com.google.ai.edge.gallery.storybox.domain.usecase

import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import com.google.ai.edge.gallery.storybox.data.repository.ParentSettingsRepository
import javax.inject.Inject

class UpdateParentSettingsUseCase
@Inject
constructor(private val repository: ParentSettingsRepository) {
  suspend operator fun invoke(settings: ParentSettings) = repository.updateSettings(settings)
}

