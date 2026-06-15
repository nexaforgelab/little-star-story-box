package com.google.ai.edge.gallery.storybox.data.repository

import com.google.ai.edge.gallery.storybox.data.db.ParentSettingsDao
import com.google.ai.edge.gallery.storybox.data.db.toEntity
import com.google.ai.edge.gallery.storybox.data.db.toParentSettings
import com.google.ai.edge.gallery.storybox.data.model.ParentSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ParentSettingsRepository {
  fun observeSettings(): Flow<ParentSettings>

  suspend fun getSettings(): ParentSettings

  suspend fun updateSettings(settings: ParentSettings)
}

@Singleton
class RoomParentSettingsRepository
@Inject
constructor(private val parentSettingsDao: ParentSettingsDao) : ParentSettingsRepository {
  override fun observeSettings(): Flow<ParentSettings> =
    parentSettingsDao.observeSettings().map { it?.toParentSettings() ?: ParentSettings() }

  override suspend fun getSettings(): ParentSettings =
    parentSettingsDao.getSettings()?.toParentSettings() ?: ParentSettings()

  override suspend fun updateSettings(settings: ParentSettings) {
    val existing = parentSettingsDao.getSettings()
    val now = System.currentTimeMillis()
    parentSettingsDao.upsert(
      settings
        .toEntity(now = existing?.createdAt ?: now)
        .copy(updatedAt = now)
    )
  }
}

