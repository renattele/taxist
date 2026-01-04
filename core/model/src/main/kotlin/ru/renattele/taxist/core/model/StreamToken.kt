package ru.renattele.taxist.core.model

sealed class StreamToken {
  data class Text(val content: String) : StreamToken()

  data class ToolCallStart(val toolName: String, val arguments: String) : StreamToken()

  data class ToolCallResult(val toolName: String, val result: String) : StreamToken()

  data class Error(val message: String) : StreamToken()

  data object Complete : StreamToken()
}
