package ru.renattele.taxist.core.model

data class Message(
    val id: Long,
    val conversationId: Long,
    val sender: Sender,
    val content: MessageContent,
    val timestamp: Long,
    val status: MessageStatus
)

