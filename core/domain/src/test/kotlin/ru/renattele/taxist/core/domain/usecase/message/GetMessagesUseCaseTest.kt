package ru.renattele.taxist.core.domain.usecase.message

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.MessageStatus
import ru.renattele.taxist.core.model.Sender

class GetMessagesUseCaseTest {

  private lateinit var messageStore: MessageRepository
  private lateinit var useCase: GetMessagesUseCase

  @Before
  fun setup() {
    messageStore = mockk()
    useCase = GetMessagesUseCase(messageStore)
  }

  @Test
  fun `invoke returns flow from message store`() = runTest {
    val messages = listOf(
      Message(
        id = 1L,
        conversationId = 1L,
        sender = Sender.User("User"),
        content = MessageContent.Text("Hello"),
        timestamp = System.currentTimeMillis(),
        status = MessageStatus.SENT
      )
    )
    every { messageStore.getMessages() } returns flowOf(messages)

    useCase(conversationId = 1L).test {
      assertEquals(messages, awaitItem())
      awaitComplete()
    }

    verify { messageStore.getMessages() }
  }

  @Test
  fun `invoke returns empty list when no messages`() = runTest {
    every { messageStore.getMessages() } returns flowOf(emptyList())

    useCase(conversationId = 1L).test {
      assertEquals(emptyList<Message>(), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun `invoke emits multiple updates when messages change`() = runTest {
    val message1 = Message(
      id = 1L,
      conversationId = 1L,
      sender = Sender.User("User"),
      content = MessageContent.Text("First"),
      timestamp = System.currentTimeMillis(),
      status = MessageStatus.SENT
    )
    val message2 = Message(
      id = 2L,
      conversationId = 1L,
      sender = Sender.Assistant,
      content = MessageContent.Text("Second"),
      timestamp = System.currentTimeMillis(),
      status = MessageStatus.SENT
    )

    every { messageStore.getMessages() } returns flowOf(
      listOf(message1),
      listOf(message1, message2)
    )

    useCase(conversationId = 1L).test {
      assertEquals(listOf(message1), awaitItem())
      assertEquals(listOf(message1, message2), awaitItem())
      awaitComplete()
    }
  }
}
