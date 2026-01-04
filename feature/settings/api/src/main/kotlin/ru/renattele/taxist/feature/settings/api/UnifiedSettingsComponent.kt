package ru.renattele.taxist.feature.settings.api

import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.feature.providers.api.ProvidersComponent

interface UnifiedSettingsComponent {
  val state: Value<State>
  val effects: Flow<Effect>
  val settingsComponent: SettingsComponent
  val providersComponent: ProvidersComponent

  fun onEvent(event: Event)

  sealed interface Event {
    data class TabSelected(val tab: SettingsTab) : Event
    data object RerunOnboarding : Event
  }

  sealed interface Effect {
    data object NavigateToOnboarding : Effect
  }

  enum class SettingsTab {
    CHAT,
    PROVIDERS,
    TOOLS
  }

  data class State(
    val selectedTab: SettingsTab = SettingsTab.CHAT
  )
}
