package ru.renattele.taxist.core.ai

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.containsToolCalls
import ai.koog.agents.core.dsl.extension.executeMultipleTools
import ai.koog.agents.core.dsl.extension.extractToolCalls
import ai.koog.agents.core.dsl.extension.requestLLMMultiple
import ai.koog.agents.core.dsl.extension.sendMultipleToolResults
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIClientSettings
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.llms.SingleLLMPromptExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.streaming.StreamFrame
import io.ktor.client.HttpClient
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.io.files.Path
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.Sender
import ru.renattele.taxist.core.model.StreamToken

private val logger = KotlinLogging.logger {}

class AiServiceImpl(
  private val preferencesRepository: PreferencesRepository
) : AiService {

  companion object {
    const val DEFAULT_SYSTEM_PROMPT =
      "You are a helpful Android assistant with direct access to the user's device through tools. " +
        "CRITICAL RULES:\n" +
        "1. ALWAYS use tools proactively when relevant - don't just describe what you could do\n" +
        "2. When user shares screenshots: analyze them AND use relevant tools (getDeviceInfo, getInstalledApps, etc.)\n" +
        "3. When user asks about apps: CALL getInstalledApps to give real data, not examples\n" +
        "4. When user wants to open apps: CALL openApp, don't just explain how\n" +
        "5. When user asks about their device: CALL getDeviceInfo for actual specs\n" +
        "6. When user wants to search/find information: CALL searchWeb, don't make up answers\n" +
        "7. Prefer actions over explanations - the user expects you to DO things, not just talk about them\n\n" +
        "Available capabilities: device info, app management, app launching, web search. Use them!"
  }

  override suspend fun generateResponseWithAgent(
    provider: AiProvider,
    query: String,
    toolRegistry: ToolRegistry,
    conversationHistory: List<Message>
  ): String {
    logger.info { "=== FUNCTIONAL AGENT REQUEST ===" }
    logger.info { "Provider: ${provider.displayName}" }
    logger.info { "Query: $query" }
    logger.info { "Tools available: ${toolRegistry.tools.size}" }
    toolRegistry.tools.forEach { tool ->
      logger.info { "  - ${tool.descriptor.name}: ${tool.descriptor.description}" }
    }

    return try {
      val client = createOpenAIClient(provider)
      val executor = SingleLLMPromptExecutor(client)
      val model = createLLModel(provider)

      val systemPrompt = buildSystemPrompt(conversationHistory)

      val agent = AIAgent<String, String>(
        promptExecutor = executor,
        systemPrompt = systemPrompt,
        llmModel = model,
        toolRegistry = toolRegistry,
        temperature = 0.7,
        strategy = functionalStrategy { input ->
          logger.info { "Functional strategy: processing input" }

          var responses = requestLLMMultiple(input)
          logger.info { "Initial response received, checking for tool calls..." }

          var iteration = 0
          while (responses.containsToolCalls()) {
            iteration++
            logger.info { "Tool execution iteration $iteration" }

            val pendingCalls = extractToolCalls(responses)
            logger.info { "Executing ${pendingCalls.size} tool(s)" }

            val results = executeMultipleTools(pendingCalls)
            logger.info { "Tool execution completed, sending results back to LLM" }

            responses = sendMultipleToolResults(results)
          }

          logger.info { "No more tool calls, extracting final response" }

          responses.single().asAssistantMessage().content
        }
      )

      logger.info { "Running functional agent with query: $query" }

      val result = agent.run(query)

      logger.info { "Agent completed successfully" }
      logger.info { "Result: ${result.take(200)}..." }

      result
    } catch (e: Exception) {
      logger.error(e) { "Functional agent execution failed: ${e.message}" }
      throw e
    }
  }

  override fun generateStreamingResponse(
    provider: AiProvider,
    messages: List<Message>,
    toolRegistry: ToolRegistry?
  ): Flow<StreamToken> = flow {
    logger.info { "=== STREAMING REQUEST ===" }
    logger.info { "Provider: ${provider.displayName}" }
    logger.info { "Provider supports tools: ${provider.supportsTools}" }
    logger.info { "ToolRegistry provided: ${toolRegistry != null}" }
    if (toolRegistry != null) {
      logger.info { "ToolRegistry has ${toolRegistry.tools.size} tools" }
      toolRegistry.tools.forEach { tool ->
        logger.info { "  - Tool: ${tool.descriptor.name}" }
      }
    }

    try {
      val client = createOpenAIClient(provider)
      val executor = SingleLLMPromptExecutor(client)
      val model = createLLModel(provider)
      val promptObj = buildPrompt(messages)

      val streamFlow = if (provider.supportsTools && toolRegistry != null) {
        logger.info { "Using tool registry with ${toolRegistry.tools.size} tools" }
        val toolDescriptors = toolRegistry.tools.map { it.descriptor }
        logger.info { "Tool descriptors: ${toolDescriptors.map { it.name }}" }
        executor.executeStreaming(
          prompt = promptObj,
          model = model,
          tools = toolDescriptors
        )
      } else {
        logger.warn { "NOT using tools - supportsTools=${provider.supportsTools}, registry=${toolRegistry != null}" }
        executor.executeStreaming(prompt = promptObj, model = model)
      }

      streamFlow.collect { frame ->
        when (frame) {
          is StreamFrame.Append -> {
            emit(StreamToken.Text(frame.text))
          }

          is StreamFrame.ToolCall -> {
            emit(StreamToken.ToolCallStart(frame.name, frame.content))
          }

          is StreamFrame.End -> {
            logger.debug { "Stream ended with reason: ${frame.finishReason}" }
            emit(StreamToken.Complete)
          }
        }
      }
    } catch (e: Exception) {
      logger.error(e) { "Streaming failed: ${e.message}" }
      emit(StreamToken.Error(e.message ?: "Unknown error"))
    }
  }.catch { e ->
    logger.error(e) { "Flow error: ${e.message}" }
    emit(StreamToken.Error(e.message ?: "Flow error"))
  }

  override suspend fun generateResponse(provider: AiProvider, messages: List<Message>): String {
    logger.debug { "Generating response with provider: ${provider.displayName}" }
    return try {
      generateStreamingResponse(provider, messages, null)
        .filterIsInstance<StreamToken.Text>()
        .map { it.content }
        .toList()
        .joinToString("")
    } catch (e: Exception) {
      logger.error(e) { "Failed to generate response with provider ${provider.displayName}: ${e.message}" }
      throw e
    }
  }

  private suspend fun buildSystemPrompt(conversationHistory: List<Message>): String {
    val customPrompt = preferencesRepository.getSystemPrompt()
    val basePrompt = customPrompt?.takeIf { it.isNotBlank() } ?: DEFAULT_SYSTEM_PROMPT

    if (conversationHistory.isEmpty()) {
      return basePrompt
    }

    val contextMessages = conversationHistory
      .takeLast(5)
      .joinToString("\n") { msg ->
        val sender = when (msg.sender) {
          is Sender.User -> "User"
          is Sender.Assistant -> "Assistant"
          is Sender.System -> "System"
        }
        "$sender: ${messageContentToString(msg.content)}"
      }

    return """
      $basePrompt

      Recent conversation:
      $contextMessages
    """.trimIndent()
  }

  private fun messageContentToString(content: MessageContent): String {
    return when (content) {
      is MessageContent.Text -> content.text
      is MessageContent.Image -> "[Image: ${content.imageUrl}]"
      is MessageContent.Audio -> "[Audio: ${content.audioUrl}]"
      is MessageContent.ToolCall -> "[Tool Call: ${content.toolName}]"
      is MessageContent.ToolResponse -> "[Tool Response: ${content.output}]"
    }
  }

  private fun createOpenAIClient(provider: AiProvider): OpenAILLMClient {
    return OpenAILLMClient(
      apiKey = provider.apiKey,
      settings = OpenAIClientSettings(
        provider.baseUrl ?: "https://api.openai.com"
      ),
      baseClient = HttpClient {
        install(Logging) {
          level = LogLevel.ALL
        }
      }
    )
  }

  private fun createLLModel(provider: AiProvider): LLModel {
    return LLModel(
      provider = LLMProvider.OpenAI,
      id = provider.model,
      capabilities = listOf(
        LLMCapability.Temperature,
        LLMCapability.Tools,
        LLMCapability.Schema.JSON.Standard,
        LLMCapability.OpenAIEndpoint.Completions,
        LLMCapability.Completion,
        LLMCapability.Vision.Image
      ),
      contextLength = 128_000,
      maxOutputTokens = 16_384
    )
  }

  private fun buildPrompt(messages: List<Message>) = prompt("chat") {
    var i = 0
    println(messages)
    while (i < messages.size) {
      val message = messages[i]

      when (message.sender) {
        is Sender.System -> {
          system(messageContentToString(message.content))
          i++
        }

        is Sender.User -> {
          val nextMessage = messages.getOrNull(i + 1)
          val hasImage = nextMessage?.sender is Sender.User &&
            nextMessage.content is MessageContent.Image

          if (hasImage && message.content is MessageContent.Text) {
            val textContent = (message.content as MessageContent.Text).text
            val imageUri = (nextMessage.content as MessageContent.Image).imageUrl

            val filePath = imageUri.removePrefix("file://")

            user {
              text(textContent)
              image(Path(filePath))
            }
            logger.debug { "Sent multimodal message with text and image from path: $filePath" }
            i += 2
          } else {
            user(messageContentToString(message.content))
            i++
          }
        }

        is Sender.Assistant -> {
          assistant(messageContentToString(message.content))
          i++
        }
      }
    }
  }
}
