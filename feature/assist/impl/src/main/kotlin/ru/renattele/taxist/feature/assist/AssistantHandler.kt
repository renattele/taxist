package ru.renattele.taxist.feature.assist

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.MessageStatus
import ru.renattele.taxist.core.model.Sender
import ru.renattele.taxist.core.model.StreamToken
import ru.renattele.taxist.feature.assist.api.AssistComponent.ConversationTurn

private val logger = KotlinLogging.logger {}

internal class AssistantHandler(
  private val providerRepository: ProviderRepository,
  private val aiService: AiService,
  private val toolRegistryProvider: ToolRegistryProvider,
  private val preferencesRepository: PreferencesRepository,
  private val scope: CoroutineScope
) {
  companion object {
    private const val DEFAULT_SYSTEM_PROMPT =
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

  private suspend fun getSystemPrompt(): String {
    return preferencesRepository.getSystemPrompt()?.takeIf { it.isNotBlank() }
      ?: DEFAULT_SYSTEM_PROMPT
  }
  private fun buildConversationContext(
    conversationHistory: List<ConversationTurn>
  ): String {
    if (conversationHistory.isEmpty()) return ""

    return buildString {
      appendLine("Previous conversation:")
      conversationHistory.forEach { turn ->
        appendLine("User: ${turn.userMessage.text}")
        appendLine("Assistant: ${turn.assistantMessage.text}")
      }
      appendLine()
    }
  }

  private fun buildMessagesFromHistory(
    conversationHistory: List<ConversationTurn>,
    currentQuery: String,
    currentImageUri: String?
  ): List<Message> {
    val messages = mutableListOf<Message>()
    var messageId = 0L

    conversationHistory.forEach { turn ->
      messages.add(
        Message(
          id = messageId++,
          conversationId = 0,
          sender = Sender.User("User"),
          content = MessageContent.Text(turn.userMessage.text),
          timestamp = turn.userMessage.timestamp,
          status = MessageStatus.SENT
        )
      )

      turn.userMessage.imageUri?.let { uri ->
        messages.add(
          Message(
            id = messageId++,
            conversationId = 0,
            sender = Sender.User("User"),
            content = MessageContent.Image(uri),
            timestamp = turn.userMessage.timestamp,
            status = MessageStatus.SENT
          )
        )
      }

      messages.add(
        Message(
          id = messageId++,
          conversationId = 0,
          sender = Sender.Assistant,
          content = MessageContent.Text(turn.assistantMessage.text),
          timestamp = turn.assistantMessage.timestamp,
          status = MessageStatus.SENT
        )
      )
    }

    messages.add(
      Message(
        id = messageId++,
        conversationId = 0,
        sender = Sender.User("User"),
        content = MessageContent.Text(currentQuery),
        timestamp = System.currentTimeMillis(),
        status = MessageStatus.SENT
      )
    )

    // Add current image if present
    currentImageUri?.let { uri ->
      messages.add(
        Message(
          id = messageId++,
          conversationId = 0,
          sender = Sender.User("User"),
          content = MessageContent.Image(uri),
          timestamp = System.currentTimeMillis(),
          status = MessageStatus.SENT
        )
      )
    }

    return messages
  }

  fun handleQuery(
    query: String,
    imageUri: String?,
    conversationHistory: List<ConversationTurn>,
    onStreamingToken: (String) -> Unit,
    onToolCallStart: (String) -> Unit,
    onToolCallComplete: (String, String) -> Unit,
    onComplete: (String) -> Unit,
    onError: (String) -> Unit
  ): Job {
    return scope.launch {
      try {
        logger.info { "Handling query: $query with image: ${imageUri != null}" }

        val provider = providerRepository.getActiveProvider()
        if (provider == null) {
          onError("No AI provider configured. Please add one in settings.")
          return@launch
        }

        logger.info { "Provider: ${provider.displayName}, supports tools: ${provider.supportsTools}" }

        val messages = buildMessagesFromHistory(
          conversationHistory = conversationHistory,
          currentQuery = query,
          currentImageUri = imageUri
        )

        val toolRegistry = if (provider.supportsTools) {
          toolRegistryProvider.getToolRegistry()
        } else {
          null
        }

        if (toolRegistry != null && toolRegistry.tools.isNotEmpty() && imageUri == null) {
          logger.info { "Using agent for tool execution" }
          runAgentWithTools(
            provider = provider,
            query = query,
            conversationHistory = conversationHistory,
            toolRegistry = toolRegistry,
            onStreamingToken = onStreamingToken,
            onToolCallStart = onToolCallStart,
            onToolCallComplete = onToolCallComplete,
            onComplete = onComplete,
            onError = onError
          )
        } else {
          logger.info { "Using streaming mode (no tools)" }
          val responseBuilder = StringBuilder()
          var hasError = false

          val systemPrompt = getSystemPrompt()
          val systemMessage = Message(
            id = -1,
            conversationId = 0,
            sender = Sender.System("system"),
            content = MessageContent.Text(systemPrompt),
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.SENT
          )
          val messagesWithSystem = listOf(systemMessage) + messages

          aiService.generateStreamingResponse(provider, messagesWithSystem, null)
            .collect { token ->
              when (token) {
                is StreamToken.Text -> {
                  responseBuilder.append(token.content)
                  onStreamingToken(responseBuilder.toString())
                }

                is StreamToken.Complete -> {
                  logger.info { "Streaming complete, total length: ${responseBuilder.length}" }
                }

                is StreamToken.Error -> {
                  logger.error { "Streaming error: ${token.message}" }
                  hasError = true
                  onError(token.message)
                }

                else -> {}
              }
            }

          // Call onComplete after the entire flow has completed
          if (!hasError) {
            logger.info { "Flow completed, calling onComplete with ${responseBuilder.length} chars" }
            onComplete(responseBuilder.toString())
          }
        }
      } catch (e: Exception) {
        logger.error(e) { "Error handling query: ${e.message}" }
        onError(e.message ?: "Unknown error")
      }
    }
  }

  private suspend fun runAgentWithTools(
    provider: AiProvider,
    query: String,
    conversationHistory: List<ConversationTurn>,
    toolRegistry: ToolRegistry,
    onStreamingToken: (String) -> Unit,
    onToolCallStart: (String) -> Unit,
    onToolCallComplete: (String, String) -> Unit,
    onComplete: (String) -> Unit,
    onError: (String) -> Unit
  ) {
    try {
      val client = OpenAILLMClient(
        apiKey = provider.apiKey,
        settings = OpenAIClientSettings(provider.baseUrl ?: "https://api.openai.com"),
        baseClient = HttpClient {
          install(Logging) {
            level = LogLevel.ALL
          }
        }
      )
      val executor = SingleLLMPromptExecutor(client)
      val model = LLModel(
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

      val responseBuilder = StringBuilder()
      val toolResultsText = StringBuilder()

      val conversationContext = buildConversationContext(conversationHistory)

      logger.info { "Starting agent execution for tool handling" }

      val systemPrompt = getSystemPrompt()

      val agent = AIAgent<String, String>(
        promptExecutor = executor,
        systemPrompt = systemPrompt,
        llmModel = model,
        toolRegistry = toolRegistry,
        temperature = 0.7,
        strategy = functionalStrategy { input ->
          var responses = requestLLMMultiple(input)

          // Execute all tool calls
          while (responses.containsToolCalls()) {
            val pendingCalls = extractToolCalls(responses)
            logger.info { "Executing ${pendingCalls.size} tool(s)" }

            pendingCalls.forEach { pendingCall ->
              onToolCallStart(pendingCall.tool)
            }

            val results = executeMultipleTools(pendingCalls)

            results.forEach { result ->
              logger.info { "Tool ${result.tool} completed" }
              onToolCallComplete(result.tool, "Done")
              toolResultsText.append("Tool '${result.tool}' returned: ${result.result}\n")
            }

            responses = sendMultipleToolResults(results)
          }

          ""
        }
      )

      val agentInput = if (conversationContext.isNotEmpty()) {
        "${conversationContext}Current user query: $query"
      } else {
        query
      }
      agent.run(agentInput)
      logger.info { "Tool execution complete" }

      val finalPrompt = if (toolResultsText.isNotEmpty()) {
        logger.info { "Building prompt with tool results" }
        prompt("assistant_with_tools") {
          system(systemPrompt)
          if (conversationContext.isNotEmpty()) {
            user(conversationContext)
          }
          user(query)
          user("Here are the tool results:\n${toolResultsText}\n\nPlease provide a natural, helpful response based on these results.")
        }
      } else {
        logger.info { "No tools used, streaming normal response" }
        prompt("assistant") {
          system(systemPrompt)
          if (conversationContext.isNotEmpty()) {
            user(conversationContext)
          }
          user(query)
        }
      }

      logger.info { "Starting response stream" }
      executor.executeStreaming(
        prompt = finalPrompt,
        model = model,
        tools = emptyList()
      ).collect { frame ->
        when (frame) {
          is StreamFrame.Append -> {
            responseBuilder.append(frame.text)
            onStreamingToken(responseBuilder.toString())
            logger.debug { "Stream token, total length: ${responseBuilder.length}" }
          }

          is StreamFrame.End -> {
            logger.info { "Response streaming complete, total: ${responseBuilder.length} chars" }
          }

          else -> {}
        }
      }

      onComplete(responseBuilder.toString())
    } catch (e: Exception) {
      logger.error(e) { "Agent failed: ${e.message}" }
      onError(e.message ?: "Unknown error")
    }
  }
}
