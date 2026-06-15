package com.google.ai.edge.gallery.storybox.data.repository

import com.google.ai.edge.gallery.storybox.data.db.ListeningHistoryDao
import com.google.ai.edge.gallery.storybox.data.db.ListeningHistoryEntity
import com.google.ai.edge.gallery.storybox.data.db.StoryDao
import com.google.ai.edge.gallery.storybox.data.db.toEntity
import com.google.ai.edge.gallery.storybox.data.db.toStory
import com.google.ai.edge.gallery.storybox.data.model.Story
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface StoryRepository {
  fun observeStories(): Flow<List<Story>>

  fun observeFavoriteStories(): Flow<List<Story>>

  fun observeStory(id: String): Flow<Story?>

  suspend fun getStory(id: String): Story?

  suspend fun saveStory(story: Story)

  suspend fun setFavorite(storyId: String, favorite: Boolean)

  suspend fun markPlayed(storyId: String)

  suspend fun deleteStory(storyId: String)

  suspend fun clearStories()
}

@Singleton
class RoomStoryRepository
@Inject
constructor(
  private val storyDao: StoryDao,
  private val listeningHistoryDao: ListeningHistoryDao,
  private val dailyUsageRepository: DailyUsageRepository,
) : StoryRepository {
  override fun observeStories(): Flow<List<Story>> =
    storyDao.observeStories().map { stories -> stories.map { it.toStory() } }

  override fun observeFavoriteStories(): Flow<List<Story>> =
    storyDao.observeFavoriteStories().map { stories -> stories.map { it.toStory() } }

  override fun observeStory(id: String): Flow<Story?> =
    storyDao.observeStory(id).map { it?.toStory() }

  override suspend fun getStory(id: String): Story? = storyDao.getStory(id)?.toStory()

  override suspend fun saveStory(story: Story) {
    val isNewStory = storyDao.getStory(story.id) == null
    storyDao.upsert(story.toEntity())
    if (isNewStory) {
      dailyUsageRepository.recordStoryGenerated()
    }
  }

  override suspend fun setFavorite(storyId: String, favorite: Boolean) {
    storyDao.setFavorite(storyId = storyId, favorite = favorite, updatedAt = System.currentTimeMillis())
    dailyUsageRepository.updateFavoriteCount(storyDao.countFavorites())
  }

  override suspend fun markPlayed(storyId: String) {
    val story = storyDao.getStory(storyId) ?: return
    val now = System.currentTimeMillis()
    storyDao.markPlayed(storyId = storyId, playedAt = now)
    listeningHistoryDao.insert(
      ListeningHistoryEntity(
        storyId = storyId,
        title = story.title,
        playedSeconds = story.durationMinutes * 60,
        completed = true,
        createdAt = now,
      )
    )
    dailyUsageRepository.recordStoryPlayed(story.durationMinutes)
  }

  override suspend fun deleteStory(storyId: String) {
    storyDao.deleteById(storyId)
  }

  override suspend fun clearStories() {
    storyDao.clear()
    listeningHistoryDao.clear()
    dailyUsageRepository.clear()
  }
}
