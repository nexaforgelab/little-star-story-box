package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageDao {
  @Query("SELECT * FROM daily_usage ORDER BY date DESC LIMIT 30")
  fun observeRecentUsage(): Flow<List<DailyUsageEntity>>

  @Query("SELECT * FROM daily_usage WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): DailyUsageEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(usage: DailyUsageEntity)

  @Query("DELETE FROM daily_usage")
  suspend fun clear()
}
