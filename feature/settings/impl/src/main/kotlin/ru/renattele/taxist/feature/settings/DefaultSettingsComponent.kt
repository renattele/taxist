package ru.renattele.taxist.feature.settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.domain.usecase.mcp.AddMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.DeleteMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.ListMcpServersUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.ToggleMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.UpdateMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.tools.GetToolPreferencesUseCase
import ru.renattele.taxist.core.domain.usecase.tools.UpdateToolPreferenceUseCase
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.ui.state.LoadingState
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import java.util.UUID

private val logger = KotlinLogging.logger {}

class DefaultSettingsComponent(
  componentContext: ComponentContext,
  private val getToolPreferencesUseCase: GetToolPreferencesUseCase,
  private val updateToolPreferenceUseCase: UpdateToolPreferenceUseCase,
  private val listMcpServersUseCase: ListMcpServersUseCase,
  private val addMcpServerUseCase: AddMcpServerUseCase,
  private val updateMcpServerUseCase: UpdateMcpServerUseCase,
  private val toggleMcpServerUseCase: ToggleMcpServerUseCase,
  private val deleteMcpServerUseCase: DeleteMcpServerUseCase,
  private val getServerConnectionStatusUseCase: GetServerConnectionStatusUseCase,
  private val mcpClientManager: McpClientManager,
  private val preferencesRepository: PreferencesRepository
) : SettingsComponent, ComponentContext by componentContext {

  private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  private val _state = MutableValue(SettingsComponent.State())
  override val state: Value<SettingsComponent.State> = _state

  private val _effects = MutableSharedFlow<SettingsComponent.Effect>()
  override val effects: Flow<SettingsComponent.Effect> = _effects

  init {
    lifecycle.doOnCreate {
      loadSettings()
    }

    lifecycle.doOnDestroy {
      componentScope.cancel()
    }
  }

  override fun onEvent(event: SettingsComponent.Event) {
    when (event) {
      is SettingsComponent.Event.ToolToggle -> handleToolToggle(event.toolId, event.enabled)
      is SettingsComponent.Event.ExaApiKeyChange -> handleExaApiKeyChange(event.apiKey)
      is SettingsComponent.Event.SystemPromptChange -> handleSystemPromptChange(event.systemPrompt)
      is SettingsComponent.Event.ServerToggle -> handleServerToggle(event.serverId, event.enabled)
      is SettingsComponent.Event.AddServer -> handleAddServer(event)
      is SettingsComponent.Event.UpdateServer -> handleUpdateServer(event.server)
      is SettingsComponent.Event.DeleteServer -> handleDeleteServer(event.serverId)
      is SettingsComponent.Event.ShowServerBottomSheet -> handleShowServerBottomSheet(event.server)
      is SettingsComponent.Event.HideServerBottomSheet -> handleHideServerBottomSheet()
    }
  }

  private fun handleToolToggle(toolId: String, enabled: Boolean) {
    logger.debug { "Toggling tool: $toolId to $enabled" }
    componentScope.launch {
      try {
        updateToolPreferenceUseCase(toolId, enabled).getOrThrow()
        logger.debug { "Successfully toggled tool: $toolId" }
      } catch (e: Exception) {
        logger.error(e) { "Failed to toggle tool $toolId: ${e.message}" }
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to update tool: ${e.message}"))
      }
    }
  }

  private fun handleExaApiKeyChange(apiKey: String?) {
    logger.debug { "Updating Exa API key" }
    componentScope.launch {
      try {
        preferencesRepository.setExaApiKey(apiKey)
        logger.debug { "Successfully updated Exa API key" }
        _state.value = _state.value.copy(exaApiKey = apiKey)
      } catch (e: Exception) {
        logger.error(e) { "Failed to update Exa API key: ${e.message}" }
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to update API key: ${e.message}"))
      }
    }
  }

  private fun handleSystemPromptChange(systemPrompt: String?) {
    logger.debug { "Updating system prompt" }
    componentScope.launch {
      try {
        preferencesRepository.setSystemPrompt(systemPrompt)
        logger.debug { "Successfully updated system prompt" }
        _state.value = _state.value.copy(systemPrompt = systemPrompt)
      } catch (e: Exception) {
        logger.error(e) { "Failed to update system prompt: ${e.message}" }
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to update system prompt: ${e.message}"))
      }
    }
  }

  private fun handleServerToggle(serverId: String, enabled: Boolean) {
    logger.debug { "Toggling server: $serverId to $enabled" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        toggleMcpServerUseCase(serverId, enabled).getOrThrow()

        if (!enabled) {
          mcpClientManager.disconnect(serverId)
        }

        logger.debug { "Successfully toggled server: $serverId" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
      } catch (e: Exception) {
        logger.error(e) { "Failed to toggle server $serverId: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to update server: ${e.message}"))
      }
    }
  }

  private fun handleAddServer(event: SettingsComponent.Event.AddServer) {
    logger.debug { "Adding server: ${event.name}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        val server = McpServer(
          id = UUID.randomUUID().toString(),
          name = event.name,
          url = event.url,
          transportType = event.transportType,
          timeoutMs = event.timeoutMs,
          isEnabled = true,
          headers = event.headers
        )

        addMcpServerUseCase(server).getOrThrow()
        logger.debug { "Successfully added server: ${event.name}" }

        _state.value = _state.value.copy(
          serverBottomSheetState = SettingsComponent.ServerBottomSheetState.Hidden,
          loadingState = LoadingState.Idle
        )
        _effects.emit(SettingsComponent.Effect.ShowSuccess("Server added successfully"))
      } catch (e: Exception) {
        logger.error(e) { "Failed to add server ${event.name}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to add server: ${e.message}"))
      }
    }
  }

  private fun handleUpdateServer(server: McpServer) {
    logger.debug { "Updating server: ${server.name}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        updateMcpServerUseCase(server).getOrThrow()
        logger.debug { "Successfully updated server: ${server.name}" }

        _state.value = _state.value.copy(
          serverBottomSheetState = SettingsComponent.ServerBottomSheetState.Hidden,
          loadingState = LoadingState.Idle
        )
        _effects.emit(SettingsComponent.Effect.ShowSuccess("Server updated successfully"))
      } catch (e: Exception) {
        logger.error(e) { "Failed to update server ${server.name}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to update server: ${e.message}"))
      }
    }
  }

  private fun handleDeleteServer(serverId: String) {
    logger.debug { "Deleting server: $serverId" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        mcpClientManager.disconnect(serverId)

        deleteMcpServerUseCase(serverId).getOrThrow()
        logger.debug { "Successfully deleted server: $serverId" }

        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowSuccess("Server deleted successfully"))
      } catch (e: Exception) {
        logger.error(e) { "Failed to delete server $serverId: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to delete server: ${e.message}"))
      }
    }
  }

  private fun handleShowServerBottomSheet(server: McpServer?) {
    _state.value = _state.value.copy(
      serverBottomSheetState = if (server != null) {
        SettingsComponent.ServerBottomSheetState.Edit(server)
      } else {
        SettingsComponent.ServerBottomSheetState.AddNew
      }
    )
  }

  private fun handleHideServerBottomSheet() {
    _state.value = _state.value.copy(
      serverBottomSheetState = SettingsComponent.ServerBottomSheetState.Hidden
    )
  }

  private fun loadSettings() {
    logger.debug { "Loading MCP settings" }
    componentScope.launch {
      try {
        combine(
          getToolPreferencesUseCase(),
          listMcpServersUseCase(),
          preferencesRepository.getExaApiKeyFlow(),
          preferencesRepository.getSystemPromptFlow()
        ) { tools, servers, apiKey, systemPrompt ->
          SettingsData(tools, servers, apiKey, systemPrompt)
        }.collect { data ->
          logger.debug { "Loaded ${data.tools.size} tools and ${data.servers.size} servers" }

          val serversWithStatus = data.servers.map { server ->
            getServerConnectionStatusUseCase(server)
          }

          _state.value = _state.value.copy(
            builtInTools = data.tools,
            mcpServers = serversWithStatus,
            exaApiKey = data.apiKey,
            systemPrompt = data.systemPrompt,
            loadingState = LoadingState.Idle
          )
        }
      } catch (e: Exception) {
        logger.error(e) { "Failed to load settings: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(SettingsComponent.Effect.ShowError("Failed to load settings: ${e.message}"))
      }
    }
  }

  private data class SettingsData(
    val tools: List<ru.renattele.taxist.core.model.BuiltInTool>,
    val servers: List<McpServer>,
    val apiKey: String?,
    val systemPrompt: String?
  )
}
