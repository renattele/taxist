package ru.renattele.taxist.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_providers")
data class AiProviderEntity(
  @PrimaryKey
  val id: String,
  val displayName: String,
  val model: String,
  val apiKey: String,
  val baseUrl: String?,
  val isActive: Boolean,
  val supportsTools: Boolean = false,
  val supportsVision: Boolean = false
)
