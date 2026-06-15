package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ParentSettingsDao {
  @Query("SELECT * FROM parent_settings WHERE id = 1")
  fun observeSettings(): Flow<ParentSettingsEntity?>

  @Query("SELECT * FROM parent_settings WHERE id = 1")
  suspend fun getSettings(): ParentSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(settings: ParentSettingsEntity)
}

