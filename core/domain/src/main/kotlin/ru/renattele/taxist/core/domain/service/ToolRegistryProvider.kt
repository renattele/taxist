package ru.renattele.taxist.core.domain.service

import ai.koog.agents.core.tools.ToolRegistry

interface ToolRegistryProvider {
  suspend fun getToolRegistry(): ToolRegistry?
}
