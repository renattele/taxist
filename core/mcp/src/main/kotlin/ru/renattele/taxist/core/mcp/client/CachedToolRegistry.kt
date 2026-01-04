package ru.renattele.taxist.core.mcp.client

import ai.koog.agents.core.tools.ToolRegistry
import ru.renattele.taxist.core.model.McpServer

data class CachedToolRegistry(
  val registry: ToolRegistry,
  val cachedAt: Long,
  val configHash: Int,
  val serverId: String
) {
  fun isExpired(ttlMs: Long): Boolean {
    return System.currentTimeMillis() - cachedAt > ttlMs
  }

  fun isConfigChanged(server: McpServer): Boolean {
    return server.configHash() != configHash
  }

  companion object {
    const val DEFAULT_TTL_MS = 5 * 60 * 1000L

    fun create(registry: ToolRegistry, server: McpServer): CachedToolRegistry {
      return CachedToolRegistry(
        registry = registry,
        cachedAt = System.currentTimeMillis(),
        configHash = server.configHash(),
        serverId = server.id
      )
    }
  }
}

internal fun McpServer.configHash(): Int {
  return listOf(
    url,
    transportType,
    headers?.hashCode() ?: 0,
    timeoutMs
  ).hashCode()
}
