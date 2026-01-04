package ru.renattele.taxist.core.mcp.client

import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.mcp.McpToolRegistryProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.model.CacheStats
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.TransportType

private val logger = KotlinLogging.logger {}

class McpClientManagerImpl(
  private val coroutineScope: CoroutineScope,
  private val transportFactory: McpTransportFactory = McpTransportFactoryImpl(),
  private val cacheTtlMs: Long = CachedToolRegistry.DEFAULT_TTL_MS
) : McpClientManager {
  private val cachedRegistries = mutableMapOf<String, CachedToolRegistry>()
  private val mutex = Mutex()

  private val pendingPrefetch = mutableSetOf<String>()

  override suspend fun connectToServer(config: McpServer): Result<ToolRegistry> = runCatching {
    mutex.withLock {
      val isHttpTransport = config.transportType == TransportType.HTTP

      if (isHttpTransport) {
        val cached = cachedRegistries[config.id]
        if (cached != null && !cached.isExpired(cacheTtlMs) && !cached.isConfigChanged(config)) {
          logger.info { "✓ Using cached registry for ${config.name} (cached ${(System.currentTimeMillis() - cached.cachedAt) / 1000}s ago)" }
          return@runCatching cached.registry
        }

        when {
          cached == null -> logger.info { "Cache miss for ${config.name} - no cached entry" }
          cached.isExpired(cacheTtlMs) -> logger.info { "Cache expired for ${config.name} - refreshing" }
          cached.isConfigChanged(config) -> logger.info { "Config changed for ${config.name} - refreshing" }
        }
      } else {
        logger.info { "SSE transport requires fresh connection for ${config.name}" }
        cachedRegistries.remove(config.id)
      }

      logger.info { "Connecting to MCP server: ${config.name} at ${config.url}" }

      when (config.transportType) {
        TransportType.SSE -> {
          try {
            logger.info { "Using SSE transport to ${config.url} with ${config.timeoutMs}ms timeout" }
            logger.warn { "⚠️ SSE transport is deprecated. Modern MCP servers use HTTP/Streamable transport." }

            val hasCustomHeaders = !config.headers.isNullOrEmpty()
            if (hasCustomHeaders) {
              logger.info { "Using custom headers for authentication (${config.headers?.size} headers)" }
            }

            val registry = withTimeout(config.timeoutMs) {
              logger.debug { "Step 1: Creating SSE transport..." }

              val transport = transportFactory.createSseTransport(config.url, config.headers)
              logger.debug { "Step 2: SSE transport created, creating tool registry..." }

              val reg = McpToolRegistryProvider.fromTransport(
                transport = transport,
                name = config.name,
                version = "1.0.0"
              )
              logger.debug { "Step 3: Tool registry created with ${reg.tools.size} tools" }
              reg
            }

            logger.info { "✓ Successfully connected to MCP server: ${config.name}" }
            logger.info { "✓ Discovered ${registry.tools.size} tools from ${config.name}:" }
            registry.tools.forEach { tool ->
              logger.info { "  - ${tool.name}" }
            }

            logger.info { "✓ SSE registry created (not cached - transport closes after init)" }
            registry
          } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            logger.error { "✗ Connection timeout after ${config.timeoutMs}ms for ${config.name}" }
            throw IllegalStateException("MCP server connection timeout: ${config.name}", e)
          } catch (e: Exception) {
            logger.error(e) { "✗ Failed to connect to MCP server ${config.name}: ${e.message}" }
            logger.error { "  Error type: ${e::class.simpleName}" }
            logger.error { "  Stack trace: ${e.stackTraceToString().take(500)}" }
            throw e
          }
        }

        TransportType.HTTP -> {
          try {
            logger.info { "Using Streamable HTTP transport to ${config.url} with ${config.timeoutMs}ms timeout" }

            val hasCustomHeaders = !config.headers.isNullOrEmpty()
            if (hasCustomHeaders) {
              logger.info { "Using custom headers for authentication (${config.headers?.size} headers)" }
            }

            val registry = withTimeout(config.timeoutMs) {
              logger.debug { "Step 1: Creating Streamable HTTP transport..." }

              val transport =
                transportFactory.createStreamableHttpTransport(config.url, config.headers)
              logger.debug { "Step 2: HTTP transport created, creating tool registry..." }

              val reg = McpToolRegistryProvider.fromTransport(
                transport = transport,
                name = config.name,
                version = "1.0.0"
              )
              logger.debug { "Step 3: Tool registry created with ${reg.tools.size} tools" }
              reg
            }

            logger.info { "✓ Successfully connected to MCP server: ${config.name}" }
            logger.info { "✓ Discovered ${registry.tools.size} tools from ${config.name}:" }
            registry.tools.forEach { tool ->
              logger.info { "  - ${tool.name}" }
            }

            cachedRegistries[config.id] = CachedToolRegistry.create(registry, config)
            logger.info { "✓ Cached registry for ${config.name} (TTL: ${cacheTtlMs / 1000}s)" }
            registry
          } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            logger.error { "✗ Connection timeout after ${config.timeoutMs}ms for ${config.name}" }
            throw IllegalStateException("MCP server connection timeout: ${config.name}", e)
          } catch (e: Exception) {
            logger.error(e) { "✗ Failed to connect to MCP server ${config.name}: ${e.message}" }
            logger.error { "  Error type: ${e::class.simpleName}" }
            logger.error { "  Stack trace: ${e.stackTraceToString().take(500)}" }
            throw e
          }
        }

        TransportType.STDIO -> throw IllegalArgumentException(
          "STDIO transport type is not yet supported. Use 'HTTP' or 'SSE'."
        )
      }
    }
  }

  override fun getRegistry(serverId: String, config: McpServer?): ToolRegistry? {
    if (config != null && config.transportType == TransportType.SSE) {
      logger.debug { "SSE transport for $serverId - cache disabled" }
      return null
    }

    val cached = cachedRegistries[serverId] ?: return null

    if (cached.isExpired(cacheTtlMs)) {
      logger.debug { "Cache expired for $serverId" }
      return null
    }

    if (config != null && cached.isConfigChanged(config)) {
      logger.debug { "Config changed for $serverId" }
      return null
    }

    return cached.registry
  }

  override fun getAllRegistries(): List<ToolRegistry> {
    return cachedRegistries.values
      .filter { !it.isExpired(cacheTtlMs) }
      .map { it.registry }
  }

  override fun getCacheStats(): CacheStats {
    val now = System.currentTimeMillis()
    val entries = cachedRegistries.values.toList()
    val validEntries = entries.filter { !it.isExpired(cacheTtlMs) }
    val expiredEntries = entries.filter { it.isExpired(cacheTtlMs) }

    return CacheStats(
      totalEntries = entries.size,
      validEntries = validEntries.size,
      expiredEntries = expiredEntries.size,
      oldestEntryAgeMs = entries.minOfOrNull { now - it.cachedAt },
      newestEntryAgeMs = entries.maxOfOrNull { now - it.cachedAt }
    )
  }

  override fun prefetchInBackground(servers: List<McpServer>) {
    servers.forEach { server ->
      if (server.transportType == TransportType.SSE) {
        logger.debug { "Skipping prefetch for ${server.name} - SSE transport cannot be cached" }
        return@forEach
      }

      val cached = cachedRegistries[server.id]
      if (cached != null && !cached.isExpired(cacheTtlMs) && !cached.isConfigChanged(server)) {
        logger.debug { "Skipping prefetch for ${server.name} - already cached" }
        return@forEach
      }

      if (!pendingPrefetch.add(server.id)) {
        logger.debug { "Skipping prefetch for ${server.name} - already in progress" }
        return@forEach
      }

      coroutineScope.launch {
        try {
          logger.info { "Prefetching MCP server: ${server.name}" }
          connectToServer(server)
          logger.info { "✓ Prefetch completed for ${server.name}" }
        } catch (e: Exception) {
          logger.warn { "✗ Prefetch failed for ${server.name}: ${e.message}" }
        } finally {
          pendingPrefetch.remove(server.id)
        }
      }
    }
  }

  override suspend fun invalidateCache(serverId: String) {
    mutex.withLock {
      cachedRegistries.remove(serverId)?.let {
        logger.info { "Invalidated cache for server: $serverId" }
      }
    }
  }

  override suspend fun invalidateAllCache() {
    mutex.withLock {
      val count = cachedRegistries.size
      cachedRegistries.clear()
      logger.info { "Invalidated $count cached registries" }
    }
  }

  override suspend fun disconnect(serverId: String) {
    mutex.withLock {
      cachedRegistries.remove(serverId)?.let {
        logger.info { "Disconnected from MCP server: $serverId" }
      }
    }
  }

  override suspend fun disconnectAll() {
    mutex.withLock {
      cachedRegistries.clear()
      pendingPrefetch.clear()
      logger.info { "Disconnected from all MCP servers" }
    }
  }
}
