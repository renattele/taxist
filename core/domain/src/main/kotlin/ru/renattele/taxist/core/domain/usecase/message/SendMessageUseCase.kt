package ru.renattele.taxist.core.domain.usecase.message

import kotlinx.coroutines.flow.first
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.Sender
import ru.renattele.taxist.core.model.StreamToken

private val logger = KotlinLogging.logger {}

class SendMessageUseCase(
  private val messageRepository: MessageRepository,
  private val aiService: AiService,
  private val providerRepository: ProviderRepository,
  private val toolRegistryProvider: ToolRegistryProvider
) {
  suspend operator fun invoke(
    conversationId: Long,
    content: MessageContent
  ): Result<Long> = runCatching {
    logger.info { "!!! SendMessageUseCase.invoke() called !!!" }

    val messageId = messageRepository.addMessage(conversationId, content, Sender.User("User"))

    val provider = providerRepository.getActiveProvider()
      ?: throw IllegalStateException("No active AI provider configured")

    logger.info { "!!! Provider: ${provider.displayName}, supportsTools: ${provider.supportsTools} !!!" }

    val toolRegistry = if (provider.supportsTools) {
      try {
        toolRegistryProvider.getToolRegistry().also {
          if (it != null) {
            logger.info { "Tool registry obtained successfully with ${it.tools.size} tools" }
            it.tools.forEach { tool ->
              logger.info { "  - ${tool.descriptor.name}" }
            }
          } else {
            logger.error { "Tool registry is NULL - check ToolRegistryProviderImpl logs for errors" }
          }
        }
      } catch (e: Exception) {
        logger.error(e) { "Failed to get tool registry: ${e.message}" }
        null
      }
    } else {
      logger.info { "Provider does not support tools" }
      null
    }

    val messages = messageRepository.getMessages().first()

    val responseBuilder = StringBuilder()
    var hasError = false

    aiService.generateStreamingResponse(provider, messages, toolRegistry)
      .collect { token ->
        when (token) {
          is StreamToken.Text -> {
            responseBuilder.append(token.content)
          }

          is StreamToken.ToolCallStart -> {
            logger.info { "Tool call started: ${token.toolName} with args: ${token.arguments}" }
            messageRepository.addMessage(
              conversationId,
              MessageContent.ToolCall(token.toolName, token.arguments),
              Sender.Assistant
            )
          }

          is StreamToken.ToolCallResult -> {
            logger.info { "Tool call result: ${token.toolName} -> ${token.result}" }
            messageRepository.addMessage(
              conversationId,
              MessageContent.ToolResponse(toolCallId = token.toolName, output = token.result),
              Sender.System("Tool execution")
            )
          }

          is StreamToken.Error -> {
            logger.error { "Streaming error: ${token.message}" }
            hasError = true
          }

          is StreamToken.Complete -> {
            logger.debug { "Streaming complete" }
          }
        }
      }

    if (hasError) {
      throw RuntimeException("Error during AI response generation")
    }

    val finalResponse = responseBuilder.toString()
    if (finalResponse.isNotEmpty()) {
      messageRepository.addMessage(
        conversationId,
        MessageContent.Text(finalResponse),
        Sender.Assistant
      )
    }

    messageId
  }
}
