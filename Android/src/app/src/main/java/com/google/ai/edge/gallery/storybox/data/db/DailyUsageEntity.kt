package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
  @PrimaryKey val id: String,
  val date: String,
  val listeningMinutes: Int,
  val storyGeneratedCount: Int,
  val storyPlayedCount: Int,
  val favoriteCount: Int,
)

