package ru.renattele.taxist.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.Message
import ru.renattele.taxist.core.model.MessageContent
import ru.renattele.taxist.core.model.Sender

/**
 * Repository for managing messages in the current session.
 * Messages are stored in-memory and lost when the app is closed.
 */
interface MessageRepository {
  /**
   * Get all messages as a Flow that emits whenever messages change
   */
  fun getMessages(): Flow<List<Message>>

  /**
   * Add a message to the store and return its ID
   */
  fun addMessage(
    conversationId: Long,
    content: MessageContent,
    sender: Sender
  ): Long

  /**
   * Clear all messages from the store
   */
  fun clear()
}
