package ru.renattele.taxist.core.domain.usecase.message

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.Sender
import ru.renattele.taxist.core.model.StreamToken

private val logger = KotlinLogging.logger {}

sealed class StreamingResult {
  data class Token(val token: StreamToken) : StreamingResult()
  data class Complete(val messageId: Long) : StreamingResult()
}

class SendStreamingMessageUseCase(
  private val messageRepository: MessageRepository,
  private val aiService: AiService,
  private val providerRepository: ProviderRepository,
  private val toolRegistryProvider: ToolRegistryProvider
) {
  operator fun invoke(
    conversationId: Long,
    content: MessageContent
  ): Flow<StreamingResult> = flow {
    logger.info { "SendStreamingMessageUseCase.invoke() called" }

    val messageId = messageRepository.addMessage(conversationId, content, Sender.User("User"))

    val provider = providerRepository.getActiveProvider()
      ?: throw IllegalStateException("No active AI provider configured")

    logger.info { "Provider: ${provider.displayName}, supportsTools: ${provider.supportsTools}" }

    val toolRegistry = if (provider.supportsTools) {
      try {
        toolRegistryProvider.getToolRegistry().also {
          if (it != null) {
            logger.info { "Tool registry obtained with ${it.tools.size} tools" }
          }
        }
      } catch (e: Exception) {
        logger.error(e) { "Failed to get tool registry: ${e.message}" }
        null
      }
    } else {
      null
    }

    // Get conversation messages for context
    val messages = messageRepository.getMessages().first()

    val responseBuilder = StringBuilder()
    var hasError = false

    aiService.generateStreamingResponse(provider, messages, toolRegistry)
      .collect { token ->
        when (token) {
          is StreamToken.Text -> {
            responseBuilder.append(token.content)
            emit(StreamingResult.Token(token))
          }

          is StreamToken.ToolCallStart -> {
            logger.info { "Tool call started: ${token.toolName}" }
            messageRepository.addMessage(
              conversationId,
              MessageContent.ToolCall(token.toolName, token.arguments),
              Sender.Assistant
            )
            emit(StreamingResult.Token(token))
          }

          is StreamToken.ToolCallResult -> {
            logger.info { "Tool call result: ${token.toolName} -> ${token.result}" }
            messageRepository.addMessage(
              conversationId,
              MessageContent.ToolResponse(toolCallId = token.toolName, output = token.result),
              Sender.System("Tool execution")
            )
            emit(StreamingResult.Token(token))
          }

          is StreamToken.Error -> {
            logger.error { "Streaming error: ${token.message}" }
            hasError = true
            emit(StreamingResult.Token(token))
          }

          is StreamToken.Complete -> {
            logger.debug { "Streaming complete" }
            emit(StreamingResult.Token(token))
          }
        }
      }

    if (hasError) {
      throw RuntimeException("Error during AI response generation")
    }

    val finalResponse = responseBuilder.toString()
    val finalMessageId = if (finalResponse.isNotEmpty()) {
      messageRepository.addMessage(
        conversationId,
        MessageContent.Text(finalResponse),
        Sender.Assistant
      )
    } else {
      messageId
    }

    emit(StreamingResult.Complete(finalMessageId))
  }
}
