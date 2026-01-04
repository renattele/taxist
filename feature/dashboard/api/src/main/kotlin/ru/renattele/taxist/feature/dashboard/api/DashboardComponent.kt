package ru.renattele.taxist.feature.dashboard.api

import androidx.compose.runtime.Immutable
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow

interface DashboardComponent {
  val state: Value<State>
  val effects: Flow<Effect>

  fun onEvent(event: Event)

  sealed interface Event {
    data object SettingsClicked : Event
  }

  sealed interface Effect {
    data object NavigateToSettings : Effect
  }

  @Immutable
  data class State(
    val userName: String = "User"
  )
}
