package ru.renattele.taxist.core.data.repository.mapper

import ru.renattele.taxist.core.common.AppJson
import ru.renattele.taxist.core.database.entity.AiProviderEntity
import ru.renattele.taxist.core.database.entity.McpServerEntity
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.ProviderId

/**
 * Maps AiProviderEntity to domain AiProvider model
 */
fun AiProviderEntity.toModel() = AiProvider(
  id = ProviderId(id),
  displayName = displayName,
  model = model,
  apiKey = apiKey,
  baseUrl = baseUrl,
  isActive = isActive,
  supportsTools = supportsTools,
  supportsVision = supportsVision
)

/**
 * Maps domain AiProvider to AiProviderEntity
 */
fun AiProvider.toEntity() =
  AiProviderEntity(
    id = id.value,
    displayName = displayName,
    model = model,
    apiKey = apiKey,
    baseUrl = baseUrl,
    isActive = isActive,
    supportsTools = supportsTools,
    supportsVision = supportsVision
  )

/**
 * Maps McpServerEntity to domain McpServer model
 */
fun McpServerEntity.toModel() = McpServer(
  id = id,
  name = name,
  url = url,
  transportType = transportType,
  commandPath = commandPath,
  commandArgs = commandArgs,
  isEnabled = isEnabled,
  timeoutMs = timeoutMs,
  createdAt = createdAt,
  headers = headers?.let { headersJson ->
    runCatching {
      AppJson.decodeFromString<Map<String, String>>(headersJson)
    }.getOrNull()
  }
)

/**
 * Maps domain McpServer to McpServerEntity
 */
fun McpServer.toEntity() = McpServerEntity(
  id = id,
  name = name,
  url = url,
  transportType = transportType,
  commandPath = commandPath,
  commandArgs = commandArgs,
  isEnabled = isEnabled,
  timeoutMs = timeoutMs,
  createdAt = createdAt,
  headers = headers?.let { headersMap ->
    if (headersMap.isNotEmpty()) AppJson.encodeToString(headersMap) else null
  }
)
