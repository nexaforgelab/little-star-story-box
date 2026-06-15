package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      StoryEntity::class,
      ParentSettingsEntity::class,
      ListeningHistoryEntity::class,
      DailyUsageEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class StoryDatabase : RoomDatabase() {
  abstract fun storyDao(): StoryDao

  abstract fun parentSettingsDao(): ParentSettingsDao

  abstract fun listeningHistoryDao(): ListeningHistoryDao

  abstract fun dailyUsageDao(): DailyUsageDao
}

