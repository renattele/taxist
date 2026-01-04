package ru.renattele.taxist.core.model

data class ToolServer(
    val name: String,
    val iconUrl: String,
    val description: String,
    val tools: List<Tool>
)

