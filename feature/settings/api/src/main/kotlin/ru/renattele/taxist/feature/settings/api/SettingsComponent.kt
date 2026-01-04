package ru.renattele.taxist.feature.settings.api

import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.BuiltInTool
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.McpServerWithStatus
import ru.renattele.taxist.core.model.TransportType
import ru.renattele.taxist.core.ui.state.LoadingState

interface SettingsComponent {
  val state: Value<State>
  val effects: Flow<Effect>

  fun onEvent(event: Event)

  sealed interface Event {
    data class ToolToggle(val toolId: String, val enabled: Boolean) : Event

    data class ExaApiKeyChange(val apiKey: String?) : Event

    data class SystemPromptChange(val systemPrompt: String?) : Event

    data class ServerToggle(val serverId: String, val enabled: Boolean) : Event
    data class AddServer(
      val name: String,
      val url: String,
      val transportType: TransportType,
      val timeoutMs: Long = 15_000,
      val headers: Map<String, String>? = null
    ) : Event

    data class UpdateServer(val server: McpServer) : Event
    data class DeleteServer(val serverId: String) : Event

    data class ShowServerBottomSheet(val server: McpServer? = null) : Event
    data object HideServerBottomSheet : Event
  }

  sealed interface Effect {
    data class ShowError(val message: String) : Effect
    data class ShowSuccess(val message: String) : Effect
  }

  sealed class ServerBottomSheetState {
    data object Hidden : ServerBottomSheetState()
    data object AddNew : ServerBottomSheetState()
    data class Edit(val server: McpServer) : ServerBottomSheetState()
  }

  data class State(
    val builtInTools: List<BuiltInTool> = emptyList(),
    val mcpServers: List<McpServerWithStatus> = emptyList(),
    val serverBottomSheetState: ServerBottomSheetState = ServerBottomSheetState.Hidden,
    val loadingState: LoadingState = LoadingState.Idle,
    val exaApiKey: String? = null,
    val systemPrompt: String? = null
  )
}
