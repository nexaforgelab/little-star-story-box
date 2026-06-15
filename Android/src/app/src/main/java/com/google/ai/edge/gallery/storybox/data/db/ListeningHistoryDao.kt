package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ListeningHistoryDao {
  @Query("SELECT * FROM listening_history ORDER BY createdAt DESC LIMIT 100")
  fun observeHistory(): Flow<List<ListeningHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(history: ListeningHistoryEntity)

  @Query("DELETE FROM listening_history")
  suspend fun clear()
}

