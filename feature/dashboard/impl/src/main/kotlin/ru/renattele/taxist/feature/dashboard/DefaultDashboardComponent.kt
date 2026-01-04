package ru.renattele.taxist.feature.dashboard

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import mu.KotlinLogging
import ru.renattele.taxist.feature.dashboard.api.DashboardComponent

private val logger = KotlinLogging.logger {}

class DefaultDashboardComponent(
  componentContext: ComponentContext,
  private val onSettings: () -> Unit
) : DashboardComponent, ComponentContext by componentContext {

  private val _state = MutableValue(DashboardComponent.State())
  override val state: Value<DashboardComponent.State> = _state

  private val _effects = MutableSharedFlow<DashboardComponent.Effect>()
  override val effects: Flow<DashboardComponent.Effect> = _effects

  override fun onEvent(event: DashboardComponent.Event) {
    when (event) {
      is DashboardComponent.Event.SettingsClicked -> handleSettingsClicked()
    }
  }

  private fun handleSettingsClicked() {
    logger.debug { "Settings button clicked" }
    onSettings()
  }
}
