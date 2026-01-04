package ru.renattele.taxist.core.domain.usecase.message

import ai.koog.agents.core.tools.ToolRegistry
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.MessageStatus
import ru.renattele.taxist.core.model.ProviderId
import ru.renattele.taxist.core.model.Sender
import ru.renattele.taxist.core.model.StreamToken

class SendMessageUseCaseTest {

  private lateinit var messageStore: MessageRepository
  private lateinit var aiService: AiService
  private lateinit var providerRepository: ProviderRepository
  private lateinit var toolRegistryProvider: ToolRegistryProvider
  private lateinit var useCase: SendMessageUseCase

  private val testProvider = AiProvider(
    id = ProviderId("openai"),
    displayName = "OpenAI",
    model = "gpt-4",
    apiKey = "test-key",
    isActive = true,
    supportsTools = true
  )

  private val testMessage = Message(
    id = 1L,
    conversationId = 1L,
    sender = Sender.User("User"),
    content = MessageContent.Text("Hello"),
    timestamp = System.currentTimeMillis(),
    status = MessageStatus.SENT
  )

  @Before
  fun setup() {
    messageStore = mockk(relaxed = true)
    aiService = mockk()
    providerRepository = mockk()
    toolRegistryProvider = mockk()
    useCase = SendMessageUseCase(
      messageStore,
      aiService,
      providerRepository,
      toolRegistryProvider
    )
  }

  @Test
  fun `invoke adds user message and returns success`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")
    val messageId = 1L

    every { messageStore.addMessage(conversationId, content, any()) } returns messageId
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Hi there!"),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
    assertEquals(messageId, result.getOrNull())
    verify { messageStore.addMessage(conversationId, content, Sender.User("User")) }
  }

  @Test
  fun `invoke throws when no active provider`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    coEvery { providerRepository.getActiveProvider() } returns null

    val result = useCase(conversationId, content)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalStateException)
    assertTrue(result.exceptionOrNull()?.message?.contains("No active AI provider") == true)
  }

  @Test
  fun `invoke handles streaming response correctly`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")
    val responseText = "Hello! How can I help you?"

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Hello! "),
      StreamToken.Text("How can I help you?"),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
    verify {
      messageStore.addMessage(
        conversationId,
        MessageContent.Text(responseText),
        Sender.Assistant
      )
    }
  }

  @Test
  fun `invoke handles tool calls and results`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("What's the weather?")
    val toolRegistry = mockk<ToolRegistry>()

    every { toolRegistry.tools } returns emptyList()
    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns toolRegistry
    every {
      aiService.generateStreamingResponse(testProvider, any(), toolRegistry)
    } returns flowOf(
      StreamToken.ToolCallStart("getWeather", "{\"city\":\"NYC\"}"),
      StreamToken.ToolCallResult("getWeather", "Sunny, 72F"),
      StreamToken.Text("The weather in NYC is sunny and 72F."),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
    verify {
      messageStore.addMessage(
        conversationId,
        MessageContent.ToolCall("getWeather", "{\"city\":\"NYC\"}"),
        Sender.Assistant
      )
    }
    verify {
      messageStore.addMessage(
        conversationId,
        MessageContent.ToolResponse("getWeather", "Sunny, 72F"),
        any()
      )
    }
  }

  @Test
  fun `invoke returns error on streaming error`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Partial response..."),
      StreamToken.Error("Connection lost"),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is RuntimeException)
  }

  @Test
  fun `invoke skips tool registry when provider does not support tools`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")
    val providerWithoutTools = testProvider.copy(supportsTools = false)

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns providerWithoutTools
    every {
      aiService.generateStreamingResponse(providerWithoutTools, any(), null)
    } returns flowOf(
      StreamToken.Text("Hi!"),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
    coVerify(exactly = 0) { toolRegistryProvider.getToolRegistry() }
  }

  @Test
  fun `invoke handles tool registry exception gracefully`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } throws RuntimeException("MCP error")
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Hi!"),
      StreamToken.Complete
    )

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
  }

  @Test
  fun `invoke does not add empty response to store`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(StreamToken.Complete)

    val result = useCase(conversationId, content)

    assertTrue(result.isSuccess)
    verify(exactly = 1) { messageStore.addMessage(any(), any(), any()) }
  }
}
