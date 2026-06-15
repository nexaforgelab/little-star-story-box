package com.google.ai.edge.gallery.storybox.data.repository

import com.google.ai.edge.gallery.storybox.data.db.ListeningHistoryDao
import com.google.ai.edge.gallery.storybox.data.db.ListeningHistoryEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

interface ListeningHistoryRepository {
  fun observeHistory(): Flow<List<ListeningHistoryEntity>>

  suspend fun clear()
}

@Singleton
class RoomListeningHistoryRepository
@Inject
constructor(private val listeningHistoryDao: ListeningHistoryDao) : ListeningHistoryRepository {
  override fun observeHistory(): Flow<List<ListeningHistoryEntity>> =
    listeningHistoryDao.observeHistory()

  override suspend fun clear() {
    listeningHistoryDao.clear()
  }
}

