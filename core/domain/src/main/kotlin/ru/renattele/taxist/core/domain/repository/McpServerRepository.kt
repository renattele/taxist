package ru.renattele.taxist.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.McpServer

/**
 * Repository for managing MCP server configurations.
 */
interface McpServerRepository {
  /**
   * Get all MCP servers.
   */
  fun getAllServers(): Flow<List<McpServer>>

  /**
   * Get only enabled MCP servers.
   */
  fun getEnabledServers(): Flow<List<McpServer>>

  /**
   * Get a specific MCP server by ID.
   */
  suspend fun getServerById(id: String): McpServer?

  /**
   * Add a new MCP server.
   */
  suspend fun addServer(server: McpServer)

  /**
   * Update an existing MCP server.
   */
  suspend fun updateServer(server: McpServer)

  /**
   * Delete an MCP server by ID.
   */
  suspend fun deleteServer(id: String)

  /**
   * Toggle a server's enabled status.
   */
  suspend fun toggleServer(id: String, enabled: Boolean)
}
