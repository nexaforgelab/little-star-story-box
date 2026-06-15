package com.google.ai.edge.gallery.storybox.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "listening_history")
data class ListeningHistoryEntity(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val storyId: String,
  val title: String,
  val playedSeconds: Int,
  val completed: Boolean,
  val createdAt: Long = System.currentTimeMillis(),
)

