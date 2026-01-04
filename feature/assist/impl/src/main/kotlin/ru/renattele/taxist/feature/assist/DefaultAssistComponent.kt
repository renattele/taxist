package ru.renattele.taxist.feature.assist

import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.model.ToolMetadata
import ru.renattele.taxist.core.ui.state.LoadingState
import ru.renattele.taxist.feature.assist.api.AssistComponent
import ru.renattele.taxist.feature.assist.api.AssistComponent.AssistantMessage
import ru.renattele.taxist.feature.assist.api.AssistComponent.ConversationTurn
import ru.renattele.taxist.feature.assist.api.AssistComponent.MessageStatus
import ru.renattele.taxist.feature.assist.api.AssistComponent.StreamingTurn
import ru.renattele.taxist.feature.assist.api.AssistComponent.ToolCallInfo
import ru.renattele.taxist.feature.assist.api.AssistComponent.ToolCallStatus
import ru.renattele.taxist.feature.assist.api.AssistComponent.UserMessage

private val logger = KotlinLogging.logger {}

internal class DefaultAssistComponent(
  private val providerRepository: ProviderRepository,
  private val aiService: AiService,
  private val toolRegistryProvider: ToolRegistryProvider,
  private val preferencesRepository: PreferencesRepository,
  private val onCloseSession: () -> Unit,
  private val onRequestScreenshot: () -> Unit
) : AssistComponent {

  private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  private val _state = MutableValue(AssistComponent.State())
  override val state: Value<AssistComponent.State> = _state

  private val _effects = MutableSharedFlow<AssistComponent.Effect>()
  override val effects: Flow<AssistComponent.Effect> = _effects

  private var currentQueryJob: Job? = null

  private val queryHandler = AssistantHandler(
    providerRepository = providerRepository,
    aiService = aiService,
    toolRegistryProvider = toolRegistryProvider,
    preferencesRepository = preferencesRepository,
    scope = componentScope
  )

  fun setScreenshot(uri: String?) {
    _state.value = _state.value.copy(attachedScreenshotUri = uri)
  }

  fun setSupportsVision(supports: Boolean) {
    _state.value = _state.value.copy(supportsVision = supports)
  }

  fun setVisible(visible: Boolean) {
    _state.value = _state.value.copy(isVisible = visible)
  }

  override fun onEvent(event: AssistComponent.Event) {
    when (event) {
      is AssistComponent.Event.QueryChange -> handleQueryChange(event.text)
      is AssistComponent.Event.SendQuery -> handleSendQuery()
      is AssistComponent.Event.Cancel -> handleCancel()
      is AssistComponent.Event.ClearConversation -> handleClearConversation()
      is AssistComponent.Event.AttachScreenshot -> handleAttachScreenshot()
      is AssistComponent.Event.RemoveScreenshot -> handleRemoveScreenshot()
      is AssistComponent.Event.Close -> handleClose()
      is AssistComponent.Event.BackGestureProgress -> handleBackGestureProgress(event.progress)
      is AssistComponent.Event.BackGestureComplete -> handleBackGestureComplete()
      is AssistComponent.Event.BackGestureCancelled -> handleBackGestureCancelled()
    }
  }

  private fun handleQueryChange(text: String) {
    _state.value = _state.value.copy(currentInput = text)
  }

  private fun handleSendQuery() {
    val currentState = _state.value
    if (!currentState.canSend) return


    val userMessage = UserMessage(
      text = currentState.currentInput,
      imageUri = currentState.attachedScreenshotUri,
      timestamp = System.currentTimeMillis()
    )


    val streamingTurn = StreamingTurn(
      userMessage = userMessage,
      assistantMessage = AssistantMessage(
        text = "",
        toolCalls = emptyList(),
        status = MessageStatus.STREAMING,
        timestamp = System.currentTimeMillis()
      )
    )


    _state.value = currentState.copy(
      activeStreamingTurn = streamingTurn,
      currentInput = "",
      attachedScreenshotUri = null,
      loadingState = LoadingState.Loading
    )


    currentQueryJob = queryHandler.handleQuery(
      query = userMessage.text,
      imageUri = userMessage.imageUri,
      conversationHistory = currentState.conversationHistory,
      onStreamingToken = { partialResponse ->
        logger.debug { "Streaming token received, length: ${partialResponse.length}" }
        _state.value = _state.value.copy(
          activeStreamingTurn = _state.value.activeStreamingTurn?.copy(
            assistantMessage = _state.value.activeStreamingTurn!!.assistantMessage.copy(
              text = partialResponse
            )
          )
        )
      },
      onToolCallStart = { toolName ->
        val displayInfo = ToolMetadata.getDisplayInfo(toolName)
        val newToolCall = ToolCallInfo(
          name = toolName,
          displayName = displayInfo.displayName,
          icon = displayInfo.icon,
          serverName = displayInfo.serverName,
          status = ToolCallStatus.EXECUTING,
          result = null
        )
        _state.value = _state.value.copy(
          activeStreamingTurn = _state.value.activeStreamingTurn?.copy(
            assistantMessage = _state.value.activeStreamingTurn!!.assistantMessage.copy(
              toolCalls = _state.value.activeStreamingTurn!!.assistantMessage.toolCalls + newToolCall
            )
          )
        )
      },
      onToolCallComplete = { toolName, result ->
        val updatedToolCalls = _state.value.activeStreamingTurn!!.assistantMessage.toolCalls.map {
          if (it.name == toolName) it.copy(status = ToolCallStatus.COMPLETED, result = result)
          else it
        }
        _state.value = _state.value.copy(
          activeStreamingTurn = _state.value.activeStreamingTurn?.copy(
            assistantMessage = _state.value.activeStreamingTurn!!.assistantMessage.copy(
              toolCalls = updatedToolCalls
            )
          )
        )
      },
      onComplete = { finalResponse ->
        logger.info { "onComplete called, finalResponse length: ${finalResponse.length}" }
        logger.debug { "finalResponse content: ${finalResponse.take(200)}..." }

        val streamingText = _state.value.activeStreamingTurn?.assistantMessage?.text ?: ""
        logger.info { "Current streaming text length: ${streamingText.length}" }

        val completedTurn = ConversationTurn(
          userMessage = _state.value.activeStreamingTurn!!.userMessage,
          assistantMessage = _state.value.activeStreamingTurn!!.assistantMessage.copy(
            text = finalResponse,
            status = MessageStatus.COMPLETE
          )
        )

        _state.value = _state.value.copy(
          conversationHistory = _state.value.conversationHistory + completedTurn,
          activeStreamingTurn = null,
          loadingState = LoadingState.Idle
        )
        logger.info { "Completed turn added to history, streaming turn cleared" }
      },
      onError = { error ->
        logger.error { "Query error: $error" }

        _state.value.activeStreamingTurn?.let { turn ->
          val errorTurn = ConversationTurn(
            userMessage = turn.userMessage,
            assistantMessage = turn.assistantMessage.copy(
              text = error,
              status = MessageStatus.ERROR
            )
          )
          _state.value = _state.value.copy(
            conversationHistory = _state.value.conversationHistory + errorTurn,
            activeStreamingTurn = null,
            loadingState = LoadingState.Idle
          )
        }
        componentScope.launch {
          _effects.emit(AssistComponent.Effect.ShowError(error))
        }
      }
    )
  }

  private fun handleCancel() {
    currentQueryJob?.cancel()
    currentQueryJob = null


    _state.value.activeStreamingTurn?.let { turn ->
      val errorTurn = ConversationTurn(
        userMessage = turn.userMessage,
        assistantMessage = turn.assistantMessage.copy(
          status = MessageStatus.ERROR
        )
      )
      _state.value = _state.value.copy(
        conversationHistory = _state.value.conversationHistory + errorTurn,
        activeStreamingTurn = null,
        loadingState = LoadingState.Idle
      )
    }
    logger.info { "Query cancelled by user" }
  }

  private fun handleClearConversation() {
    if (_state.value.isClearingConversation) return

    val itemCount = _state.value.conversationHistory.size
    _state.value = _state.value.copy(isClearingConversation = true)

    componentScope.launch {
      // Wait for staggered animations: 80ms per item + 400ms for animation to complete
      val animationDelay = (itemCount * 80L) + 400L
      kotlinx.coroutines.delay(animationDelay)

      _state.value = _state.value.copy(
        conversationHistory = emptyList(),
        activeStreamingTurn = null,
        currentInput = "",
        attachedScreenshotUri = null,
        isClearingConversation = false
      )
    }
  }

  private fun handleAttachScreenshot() {

    onRequestScreenshot()
  }

  private fun handleRemoveScreenshot() {
    _state.value = _state.value.copy(attachedScreenshotUri = null)
  }

  private fun handleClose() {
    onCloseSession()
  }

  private fun handleBackGestureProgress(progress: Float) {
    _state.value = _state.value.copy(
      backGestureProgress = progress.coerceIn(0f, 1f)
    )
  }

  private fun handleBackGestureComplete() {
    _state.value = _state.value.copy(isClosingFromBackGesture = true)
  }

  private fun handleBackGestureCancelled() {

    _state.value = _state.value.copy(
      isClosingFromBackGesture = false
    )
  }

  fun destroy() {
    componentScope.cancel()
  }
}
