package ru.renattele.taxist.core.model

data class ToolResult(
    val callId: String,
    val output: String,
    val isError: Boolean
)

