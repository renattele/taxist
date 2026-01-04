package ru.renattele.taxist.core.mcp

import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.asTools
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.domain.usecase.tools.GetToolPreferencesUseCase
import ru.renattele.taxist.core.mcp.tools.AndroidToolSet
import ru.renattele.taxist.core.mcp.tools.ExaToolSet
import ru.renattele.taxist.core.model.BuiltInTools
import ru.renattele.taxist.core.model.TransportType

private val logger = KotlinLogging.logger {}

class ToolRegistryProviderImpl(
  private val androidToolSet: AndroidToolSet,
  private val exaToolSet: ExaToolSet,
  private val mcpServerRepository: McpServerRepository,
  private val mcpClientManager: McpClientManager,
  private val getToolPreferencesUseCase: GetToolPreferencesUseCase,
  private val coroutineScope: CoroutineScope
) : ToolRegistryProvider {

  fun warmup() {
    coroutineScope.launch {
      try {
        val enabledServers = mcpServerRepository.getEnabledServers().firstOrNull()
        if (!enabledServers.isNullOrEmpty()) {
          val httpServers = enabledServers.filter { it.transportType == TransportType.HTTP }
          val sseServers = enabledServers.filter { it.transportType == TransportType.SSE }

          if (httpServers.isNotEmpty()) {
            logger.info { "Warming up ${httpServers.size} HTTP MCP server(s) for caching" }
            mcpClientManager.prefetchInBackground(httpServers)
          }
          if (sseServers.isNotEmpty()) {
            logger.info { "Skipping ${sseServers.size} SSE server(s) - SSE transport cannot be cached" }
          }
        }
      } catch (e: Exception) {
        logger.warn { "Failed to initiate warmup: ${e.message}" }
      }
    }
  }

  override suspend fun getToolRegistry(): ToolRegistry? {
    logger.info { "=== Building Tool Registry ===" }
    try {
      val toolStatuses = getToolPreferencesUseCase.getToolStatuses()

      val allAndroidTools = androidToolSet.asTools()
      logger.info { "Found ${allAndroidTools.size} local Android tools" }

      val allExaTools = exaToolSet.asTools()
      logger.info { "Found ${allExaTools.size} Exa search tools" }

      val allLocalTools = allAndroidTools + allExaTools

      val enabledLocalTools = allLocalTools.filter { tool ->
        val toolId = toolNameToId(tool.name)
        val isEnabled = toolStatuses[toolId] ?: true
        isEnabled
      }
      logger.info { "Enabled ${enabledLocalTools.size} local tools after filtering (${allAndroidTools.size} Android + ${allExaTools.size} Exa)" }

      val enabledServers = mcpServerRepository.getEnabledServers().firstOrNull()
      if (enabledServers.isNullOrEmpty()) {
        logger.info { "No enabled MCP servers, returning local tools only" }
        return ToolRegistry {
          tools(enabledLocalTools)
        }
      }

      logger.info { "Found ${enabledServers.size} enabled MCP server(s)" }

      val mcpRegistries = mutableListOf<ToolRegistry>()

      for (server in enabledServers) {
        try {
          logger.info { "Attempting connection to: ${server.name} (${server.url})" }

          val serverRegistry = mcpClientManager.getRegistry(server.id, server)
            ?: mcpClientManager.connectToServer(server).getOrElse { error ->
              logger.error { "Connection failed for ${server.name}: ${error.message}" }
              logger.error { "Error details: ${error.stackTraceToString().take(300)}" }
              null
            }

          if (serverRegistry != null) {
            logger.info { "✓ Successfully connected to ${server.name}" }
            logger.info { "✓ Discovered ${serverRegistry.tools.size} tools:" }
            serverRegistry.tools.forEach { tool ->
              logger.info { "    - ${tool.name}" }
            }
            mcpRegistries.add(serverRegistry)
          } else {
            logger.warn { "✗ Failed to connect to MCP server: ${server.name}" }
          }
        } catch (e: Exception) {
          logger.error(e) { "✗ Unexpected error connecting to ${server.name}: ${e.message}" }
          logger.error {
            "  Type: ${e::class.simpleName}, Details: ${
              e.stackTraceToString().take(300)
            }"
          }
        }
      }

      val combinedRegistry = ToolRegistry {
        enabledLocalTools.forEach { tool(it) }

        mcpRegistries.forEach { registry ->
          registry.tools.forEach { tool(it) }
        }
      }

      val totalMcpTools = mcpRegistries.sumOf { it.tools.size }
      logger.info {
        "Combined registry created: ${enabledLocalTools.size} local + $totalMcpTools remote = ${combinedRegistry.tools.size} total tools"
      }

      return combinedRegistry

    } catch (e: Exception) {
      logger.error(e) { "Failed to create tool registry: ${e.message}" }
      return null
    }
  }

  private fun toolNameToId(toolName: String): String {
    return when (toolName) {
      "getDeviceInfo" -> BuiltInTools.DEVICE_INFO
      "getInstalledApps" -> BuiltInTools.LIST_APPS
      "openApp" -> BuiltInTools.OPEN_APP
      "searchWeb" -> BuiltInTools.EXA_SEARCH
      else -> toolName
    }
  }
}
