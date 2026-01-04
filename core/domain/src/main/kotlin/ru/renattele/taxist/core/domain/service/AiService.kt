package ru.renattele.taxist.core.domain.service

import ai.koog.agents.core.tools.ToolRegistry
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.StreamToken

interface AiService {
  suspend fun generateResponseWithAgent(
    provider: AiProvider,
    query: String,
    toolRegistry: ToolRegistry,
    conversationHistory: List<Message> = emptyList()
  ): String

  fun generateStreamingResponse(
    provider: AiProvider,
    messages: List<Message>,
    toolRegistry: ToolRegistry? = null
  ): Flow<StreamToken>

  /**
   * Generate complete response (legacy method).
   * Maintained for backward compatibility.
   */
  suspend fun generateResponse(provider: AiProvider, messages: List<Message>): String
}
