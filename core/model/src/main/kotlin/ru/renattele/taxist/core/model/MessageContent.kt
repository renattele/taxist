package ru.renattele.taxist.core.model

sealed class MessageContent {
    data class Text(val text: String) : MessageContent()
    data class Image(val imageUrl: String) : MessageContent()
    data class Audio(val audioUrl: String) : MessageContent()
    data class ToolCall(val toolName: String, val arguments: String) : MessageContent()
    data class ToolResponse(val toolCallId: String, val output: String) : MessageContent()
}

