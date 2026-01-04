package ru.renattele.taxist.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.MessageStatus
import ru.renattele.taxist.core.model.Sender
import java.util.concurrent.atomic.AtomicLong

/**
 * In-memory message repository implementation that maintains messages for the current session only.
 * Messages are lost when the app is closed or the store is cleared.
 */
class MessageRepositoryImpl : MessageRepository {
  private val messages = mutableListOf<Message>()
  private val _messagesFlow = MutableStateFlow<List<Message>>(emptyList())
  private val messagesFlow = _messagesFlow.asStateFlow()
  private val messageIdCounter = AtomicLong(0)

  /**
   * Get all messages as a Flow that emits whenever messages change
   */
  override fun getMessages(): Flow<List<Message>> = messagesFlow

  /**
   * Add a message to the store and return its ID
   */
  override fun addMessage(
    conversationId: Long,
    content: MessageContent,
    sender: Sender
  ): Long {
    val messageId = messageIdCounter.incrementAndGet()
    val message = Message(
      id = messageId,
      conversationId = conversationId,
      sender = sender,
      content = content,
      timestamp = System.currentTimeMillis(),
      status = MessageStatus.SENT
    )

    messages.add(message)
    _messagesFlow.value = messages.toList()
    return messageId
  }

  /**
   * Clear all messages from the store
   */
  override fun clear() {
    messages.clear()
    _messagesFlow.value = emptyList()
  }
}
