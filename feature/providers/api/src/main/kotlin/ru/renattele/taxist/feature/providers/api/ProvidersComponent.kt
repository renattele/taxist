package ru.renattele.taxist.feature.providers.api

import androidx.compose.runtime.Stable
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId
import ru.renattele.taxist.core.ui.state.LoadingState

interface ProvidersComponent {
  val state: Value<State>
  val effects: Flow<Effect>

  fun onEvent(event: Event)

  sealed interface Event {
    data class ProviderSelected(val providerId: ProviderId) : Event
    data class AddProvider(
      val displayName: String,
      val model: String,
      val apiKey: String,
      val baseUrl: String?,
      val supportsTools: Boolean = true,
      val supportsVision: Boolean = false
    ) : Event

    data class UpdateProvider(val provider: AiProvider) : Event
    data class DeleteProvider(val providerId: ProviderId) : Event
    data class ShowBottomSheet(val provider: AiProvider? = null) : Event
    data object HideBottomSheet : Event
  }

  sealed interface Effect {
    data class ShowError(val message: String) : Effect
    data object ProviderAdded : Effect
    data object ProviderUpdated : Effect
    data object ProviderDeleted : Effect
  }

  sealed class BottomSheetState {
    data object Hidden : BottomSheetState()
    data object AddNew : BottomSheetState()
    data class Edit(val provider: AiProvider) : BottomSheetState()
  }

  @Stable
  data class State(
    val providers: List<AiProvider> = emptyList(),
    val activeProvider: AiProvider? = null,
    val bottomSheetState: BottomSheetState = BottomSheetState.Hidden,
    val loadingState: LoadingState = LoadingState.Idle
  )
}
