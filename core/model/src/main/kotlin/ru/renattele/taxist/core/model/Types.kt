package ru.renattele.taxist.core.model

@JvmInline
value class ProviderId(val value: String)

enum class ToolIcon {
  DEVICE_INFO,
  LIST_APPS,
  OPEN_APP,
  SEARCH,
  EXTENSION,
  CLOUD,
  DEFAULT
}

data class ToolDisplayInfo(
  val displayName: String,
  val icon: ToolIcon,
  val description: String? = null,
  val serverName: String? = null
)

data class AiProvider(
  val id: ProviderId,
  val displayName: String,
  val model: String,
  val apiKey: String = "",
  val baseUrl: String? = null,
  val isActive: Boolean = false,
  val supportsTools: Boolean = false,
  val supportsVision: Boolean = false
)

data class McpServer(
  val id: String,
  val name: String,
  val url: String,
  val transportType: TransportType,
  val commandPath: String? = null,
  val commandArgs: String? = null,
  val isEnabled: Boolean = true,
  val timeoutMs: Long = 15_000,
  val createdAt: Long = System.currentTimeMillis(),
  val headers: Map<String, String>? = null
)

data class BuiltInTool(
  val id: String,
  val name: String,
  val description: String,
  val icon: ToolIcon = ToolIcon.DEFAULT,
  val isEnabled: Boolean = true
)

data class CacheStats(
  val totalEntries: Int,
  val validEntries: Int,
  val expiredEntries: Int,
  val oldestEntryAgeMs: Long?,
  val newestEntryAgeMs: Long?
) {
  override fun toString(): String {
    return "CacheStats(total=$totalEntries, valid=$validEntries, expired=$expiredEntries, " +
      "oldest=${oldestEntryAgeMs?.let { "${it / 1000}s" } ?: "N/A"}, " +
      "newest=${newestEntryAgeMs?.let { "${it / 1000}s" } ?: "N/A"})"
  }
}

enum class ServerConnectionStatus {
  CONNECTED,
  DISCONNECTED,
  ERROR,
  CONNECTING
}

enum class TransportType {
  HTTP,
  SSE,
  STDIO
}

data class McpServerWithStatus(
  val server: McpServer,
  val status: ServerConnectionStatus,
  val errorMessage: String? = null
)

object ToolMetadata {
  private val builtInToolMapping = mapOf(
    "getDeviceInfo" to ToolDisplayInfo(
      displayName = "Device Info",
      icon = ToolIcon.DEVICE_INFO,
      description = "Getting device information"
    ),
    "getInstalledApps" to ToolDisplayInfo(
      displayName = "List Apps",
      icon = ToolIcon.LIST_APPS,
      description = "Listing installed apps"
    ),
    "openApp" to ToolDisplayInfo(
      displayName = "Open App",
      icon = ToolIcon.OPEN_APP,
      description = "Launching application"
    ),
    "searchWeb" to ToolDisplayInfo(
      displayName = "Web Search",
      icon = ToolIcon.SEARCH,
      description = "Searching the web"
    )
  )

  fun getDisplayInfo(toolName: String, serverName: String? = null): ToolDisplayInfo {
    return builtInToolMapping[toolName] ?: ToolDisplayInfo(
      displayName = formatToolName(toolName),
      icon = if (serverName != null) ToolIcon.EXTENSION else ToolIcon.DEFAULT,
      serverName = serverName
    )
  }

  private fun formatToolName(name: String): String {
    return name
      .replace("_", " ")
      .replace(Regex("([a-z])([A-Z])")) { "${it.groupValues[1]} ${it.groupValues[2]}" }
      .split(" ")
      .joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
  }
}

object BuiltInTools {
  const val DEVICE_INFO = "device_info"
  const val LIST_APPS = "list_apps"
  const val OPEN_APP = "open_app"
  const val EXA_SEARCH = "exa_search"

  val ALL_TOOLS = listOf(
    BuiltInTool(
      id = DEVICE_INFO,
      name = "Device Info",
      description = "Get device system information including model, OS version, and manufacturer",
      icon = ToolIcon.DEVICE_INFO
    ),
    BuiltInTool(
      id = LIST_APPS,
      name = "List Apps",
      description = "List installed applications on the device",
      icon = ToolIcon.LIST_APPS
    ),
    BuiltInTool(
      id = OPEN_APP,
      name = "Open App",
      description = "Launch applications by package name",
      icon = ToolIcon.OPEN_APP
    ),
    BuiltInTool(
      id = EXA_SEARCH,
      name = "Exa Search",
      description = "Search the web using Exa AI-powered neural search",
      icon = ToolIcon.SEARCH
    )
  )
}
