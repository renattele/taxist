package ru.renattele.taxist.core.domain.usecase.message

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.model.Message

class GetMessagesUseCase(
  private val messageRepository: MessageRepository
) {
  operator fun invoke(conversationId: Long): Flow<List<Message>> =
    messageRepository.getMessages()
}
