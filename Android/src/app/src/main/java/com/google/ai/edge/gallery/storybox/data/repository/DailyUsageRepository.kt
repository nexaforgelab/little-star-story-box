package com.google.ai.edge.gallery.storybox.data.repository

import com.google.ai.edge.gallery.storybox.data.db.DailyUsageDao
import com.google.ai.edge.gallery.storybox.data.db.DailyUsageEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

interface DailyUsageRepository {
  fun observeRecentUsage(): Flow<List<DailyUsageEntity>>

  suspend fun getTodayUsage(): DailyUsageEntity?

  suspend fun recordStoryGenerated()

  suspend fun recordStoryPlayed(listeningMinutes: Int)

  suspend fun updateFavoriteCount(favoriteCount: Int)

  suspend fun clear()
}

@Singleton
class RoomDailyUsageRepository
@Inject
constructor(private val dailyUsageDao: DailyUsageDao) : DailyUsageRepository {
  override fun observeRecentUsage(): Flow<List<DailyUsageEntity>> =
    dailyUsageDao.observeRecentUsage()

  override suspend fun getTodayUsage(): DailyUsageEntity? = dailyUsageDao.getById(today())

  override suspend fun recordStoryGenerated() {
    updateToday { it.copy(storyGeneratedCount = it.storyGeneratedCount + 1) }
  }

  override suspend fun recordStoryPlayed(listeningMinutes: Int) {
    updateToday {
      it.copy(
        listeningMinutes = it.listeningMinutes + listeningMinutes.coerceAtLeast(1),
        storyPlayedCount = it.storyPlayedCount + 1,
      )
    }
  }

  override suspend fun updateFavoriteCount(favoriteCount: Int) {
    updateToday { it.copy(favoriteCount = favoriteCount.coerceAtLeast(0)) }
  }

  override suspend fun clear() {
    dailyUsageDao.clear()
  }

  private suspend fun updateToday(transform: (DailyUsageEntity) -> DailyUsageEntity) {
    val date = today()
    val current =
      dailyUsageDao.getById(date)
        ?: DailyUsageEntity(
          id = date,
          date = date,
          listeningMinutes = 0,
          storyGeneratedCount = 0,
          storyPlayedCount = 0,
          favoriteCount = 0,
        )
    dailyUsageDao.upsert(transform(current))
  }

  private fun today(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
