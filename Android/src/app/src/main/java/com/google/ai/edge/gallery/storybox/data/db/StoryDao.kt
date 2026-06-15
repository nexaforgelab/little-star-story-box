package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
  @Query("SELECT * FROM stories ORDER BY updatedAt DESC")
  fun observeStories(): Flow<List<StoryEntity>>

  @Query("SELECT * FROM stories WHERE isFavorite = 1 ORDER BY updatedAt DESC")
  fun observeFavoriteStories(): Flow<List<StoryEntity>>

  @Query("SELECT * FROM stories WHERE id = :id")
  fun observeStory(id: String): Flow<StoryEntity?>

  @Query("SELECT * FROM stories WHERE id = :id")
  suspend fun getStory(id: String): StoryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(story: StoryEntity)

  @Query("UPDATE stories SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :storyId")
  suspend fun setFavorite(storyId: String, favorite: Boolean, updatedAt: Long)

  @Query("SELECT COUNT(*) FROM stories WHERE isFavorite = 1")
  suspend fun countFavorites(): Int

  @Query("UPDATE stories SET playCount = playCount + 1, lastPlayedAt = :playedAt, updatedAt = :playedAt WHERE id = :storyId")
  suspend fun markPlayed(storyId: String, playedAt: Long)

  @Query("DELETE FROM stories WHERE id = :storyId")
  suspend fun deleteById(storyId: String)

  @Query("DELETE FROM stories")
  suspend fun clear()
}
