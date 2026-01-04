package ru.renattele.taxist.feature.settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import ru.renattele.taxist.feature.settings.api.UnifiedSettingsComponent

class DefaultUnifiedSettingsComponent(
  componentContext: ComponentContext,
  override val settingsComponent: SettingsComponent,
  override val providersComponent: ProvidersComponent,
  private val onRerunOnboarding: () -> Unit
) : UnifiedSettingsComponent, ComponentContext by componentContext {

  private val _state = MutableValue(UnifiedSettingsComponent.State())
  override val state: Value<UnifiedSettingsComponent.State> = _state

  private val _effects = MutableSharedFlow<UnifiedSettingsComponent.Effect>()
  override val effects: Flow<UnifiedSettingsComponent.Effect> = _effects

  override fun onEvent(event: UnifiedSettingsComponent.Event) {
    when (event) {
      is UnifiedSettingsComponent.Event.TabSelected -> handleTabSelected(event.tab)
      is UnifiedSettingsComponent.Event.RerunOnboarding -> handleRerunOnboarding()
    }
  }

  private fun handleTabSelected(tab: UnifiedSettingsComponent.SettingsTab) {
    _state.value = _state.value.copy(selectedTab = tab)
  }

  private fun handleRerunOnboarding() {
    onRerunOnboarding()
  }
}
