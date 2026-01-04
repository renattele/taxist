package ru.renattele.taxist.core.domain.usecase.message

import ai.koog.agents.core.tools.ToolRegistry
import app.cash.turbine.test
import io.mockk.coEvery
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

class SendStreamingMessageUseCaseTest {

  private lateinit var messageStore: MessageRepository
  private lateinit var aiService: AiService
  private lateinit var providerRepository: ProviderRepository
  private lateinit var toolRegistryProvider: ToolRegistryProvider
  private lateinit var useCase: SendStreamingMessageUseCase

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
    useCase = SendStreamingMessageUseCase(
      messageStore,
      aiService,
      providerRepository,
      toolRegistryProvider
    )
  }

  @Test
  fun `invoke emits streaming tokens`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Hello "),
      StreamToken.Text("world!"),
      StreamToken.Complete
    )

    useCase(conversationId, content).test {
      val token1 = awaitItem()
      assertTrue(token1 is StreamingResult.Token)
      assertEquals(StreamToken.Text("Hello "), (token1 as StreamingResult.Token).token)

      val token2 = awaitItem()
      assertTrue(token2 is StreamingResult.Token)
      assertEquals(StreamToken.Text("world!"), (token2 as StreamingResult.Token).token)

      val token3 = awaitItem()
      assertTrue(token3 is StreamingResult.Token)
      assertEquals(StreamToken.Complete, (token3 as StreamingResult.Token).token)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Complete)

      awaitComplete()
    }
  }

  @Test
  fun `invoke adds messages to store on tool calls`() = runTest {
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
      StreamToken.ToolCallResult("getWeather", "Sunny"),
      StreamToken.Text("It's sunny!"),
      StreamToken.Complete
    )

    useCase(conversationId, content).test {
      val toolStart = awaitItem()
      assertTrue(toolStart is StreamingResult.Token)

      val toolResult = awaitItem()
      assertTrue(toolResult is StreamingResult.Token)

      val text = awaitItem()
      assertTrue(text is StreamingResult.Token)

      val completeToken = awaitItem()
      assertTrue(completeToken is StreamingResult.Token)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Complete)

      awaitComplete()
    }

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
        MessageContent.ToolResponse("getWeather", "Sunny"),
        any()
      )
    }
  }

  @Test
  fun `invoke emits Complete with message ID at end`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")
    val expectedMessageId = 5L

    every { messageStore.addMessage(any(), any(), any()) } returns expectedMessageId
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Response"),
      StreamToken.Complete
    )

    useCase(conversationId, content).test {

      val token1 = awaitItem()
      assertTrue(token1 is StreamingResult.Token)
      assertEquals(StreamToken.Text("Response"), (token1 as StreamingResult.Token).token)

      val token2 = awaitItem()
      assertTrue(token2 is StreamingResult.Token)
      assertEquals(StreamToken.Complete, (token2 as StreamingResult.Token).token)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Complete)
      assertEquals(expectedMessageId, (complete as StreamingResult.Complete).messageId)

      awaitComplete()
    }
  }

  @Test
  fun `invoke throws when no active provider`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    coEvery { providerRepository.getActiveProvider() } returns null

    useCase(conversationId, content).test {
      val error = awaitError()
      assertTrue(error is IllegalStateException)
      assertTrue(error.message?.contains("No active AI provider") == true)
    }
  }

  @Test
  fun `invoke emits error tokens`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")

    every { messageStore.addMessage(any(), any(), any()) } returns 1L
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(
      StreamToken.Text("Partial..."),
      StreamToken.Error("Connection failed"),
      StreamToken.Complete
    )

    useCase(conversationId, content).test {
      val text = awaitItem()
      assertTrue(text is StreamingResult.Token)

      val error = awaitItem()
      assertTrue(error is StreamingResult.Token)
      assertTrue((error as StreamingResult.Token).token is StreamToken.Error)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Token)

      val thrown = awaitError()
      assertTrue(thrown is RuntimeException)
    }
  }

  @Test
  fun `invoke handles provider without tool support`() = runTest {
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

    useCase(conversationId, content).test {
      val token1 = awaitItem()
      assertTrue(token1 is StreamingResult.Token)
      assertEquals(StreamToken.Text("Hi!"), (token1 as StreamingResult.Token).token)

      val token2 = awaitItem()
      assertTrue(token2 is StreamingResult.Token)
      assertEquals(StreamToken.Complete, (token2 as StreamingResult.Token).token)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Complete)
      awaitComplete()
    }
  }

  @Test
  fun `invoke returns original message ID when no response text`() = runTest {
    val conversationId = 1L
    val content = MessageContent.Text("Hello")
    val originalMessageId = 10L

    every { messageStore.addMessage(conversationId, content, any()) } returns originalMessageId
    every { messageStore.getMessages() } returns flowOf(listOf(testMessage))
    coEvery { providerRepository.getActiveProvider() } returns testProvider
    coEvery { toolRegistryProvider.getToolRegistry() } returns null
    every {
      aiService.generateStreamingResponse(testProvider, any(), null)
    } returns flowOf(StreamToken.Complete)

    useCase(conversationId, content).test {

      val token1 = awaitItem()
      assertTrue(token1 is StreamingResult.Token)
      assertEquals(StreamToken.Complete, (token1 as StreamingResult.Token).token)

      val complete = awaitItem()
      assertTrue(complete is StreamingResult.Complete)
      assertEquals(originalMessageId, (complete as StreamingResult.Complete).messageId)

      awaitComplete()
    }
  }
}
