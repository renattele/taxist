package ru.renattele.taxist.core.domain.service

import ai.koog.agents.core.tools.ToolRegistry
import ru.renattele.taxist.core.model.CacheStats
import ru.renattele.taxist.core.model.McpServer

interface McpClientManager {
  suspend fun connectToServer(config: McpServer): Result<ToolRegistry>
  fun getRegistry(serverId: String, config: McpServer? = null): ToolRegistry?
  fun getAllRegistries(): List<ToolRegistry>
  fun getCacheStats(): CacheStats
  fun prefetchInBackground(servers: List<McpServer>)
  suspend fun invalidateCache(serverId: String)
  suspend fun invalidateAllCache()
  suspend fun disconnect(serverId: String)
  suspend fun disconnectAll()
}
