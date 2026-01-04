package ru.renattele.taxist.feature.assist.api

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.ToolIcon
import ru.renattele.taxist.core.ui.state.LoadingState
import java.util.UUID

interface AssistComponent {
  val state: Value<State>
  val effects: Flow<Effect>

  fun onEvent(event: Event)

  sealed interface Event {
    data class QueryChange(val text: String) : Event
    data object SendQuery : Event
    data object Cancel : Event
    data object ClearConversation : Event

    data object AttachScreenshot : Event
    data object RemoveScreenshot : Event

    data object Close : Event
    data class BackGestureProgress(val progress: Float) : Event
    data object BackGestureComplete : Event
    data object BackGestureCancelled : Event
  }
  sealed interface Effect {
    data object CloseSession : Effect
    data class ShowError(val message: String) : Effect
    data class SpeakResponse(val text: String) : Effect
  }

  @Stable
  data class State(
    val conversationHistory: List<ConversationTurn> = emptyList(),
    val currentInput: String = "",
    val attachedScreenshotUri: String? = null,
    val activeStreamingTurn: StreamingTurn? = null,
    val loadingState: LoadingState = LoadingState.Idle,
    val supportsVision: Boolean = false,
    val backGestureProgress: Float = 0f,
    val isClosingFromBackGesture: Boolean = false,
    val isVisible: Boolean = false,
    val isClearingConversation: Boolean = false
  ) {
    val canSend: Boolean
      get() = currentInput.isNotBlank() &&
        loadingState !is LoadingState.Loading &&
        activeStreamingTurn == null

    val showInputField: Boolean
      get() = activeStreamingTurn == null ||
        activeStreamingTurn.assistantMessage.status == MessageStatus.COMPLETE ||
        activeStreamingTurn.assistantMessage.status == MessageStatus.ERROR

    val isStreaming: Boolean
      get() = activeStreamingTurn?.assistantMessage?.status == MessageStatus.STREAMING
  }

  @Immutable
  data class ToolCallInfo(
    val name: String,
    val displayName: String,
    val icon: ToolIcon = ToolIcon.DEFAULT,
    val serverName: String? = null,
    val status: ToolCallStatus,
    val result: String? = null
  )

  enum class ToolCallStatus {
    EXECUTING,
    COMPLETED,
    FAILED
  }

  @Immutable
  data class ConversationTurn(
    val id: String = UUID.randomUUID().toString(),
    val userMessage: UserMessage,
    val assistantMessage: AssistantMessage,
    val timestamp: Long = System.currentTimeMillis()
  )

  @Immutable
  data class UserMessage(
    val text: String,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
  )

  @Stable
  data class AssistantMessage(
    val text: String,
    val toolCalls: List<ToolCallInfo> = emptyList(),
    val status: MessageStatus,
    val timestamp: Long = System.currentTimeMillis()
  )

  enum class MessageStatus {
    SENDING,
    STREAMING,
    COMPLETE,
    ERROR
  }

  @Immutable
  data class StreamingTurn(
    val userMessage: UserMessage,
    val assistantMessage: AssistantMessage
  )
}
