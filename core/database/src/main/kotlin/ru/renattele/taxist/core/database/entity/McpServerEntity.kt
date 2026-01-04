package ru.renattele.taxist.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.renattele.taxist.core.model.TransportType

@Entity(tableName = "mcp_servers")
data class McpServerEntity(
  @PrimaryKey
  val id: String,
  val name: String,
  val url: String,
  val transportType: TransportType,
  val commandPath: String?,
  val commandArgs: String?,
  val isEnabled: Boolean,
  val timeoutMs: Long,
  val createdAt: Long,
  val headers: String? = null
)
