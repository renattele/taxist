package ru.renattele.taxist.feature.providers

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
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.usecase.provider.GetProvidersUseCase
import ru.renattele.taxist.core.domain.usecase.provider.SetActiveProviderUseCase
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId
import ru.renattele.taxist.core.ui.state.LoadingState
import ru.renattele.taxist.feature.providers.api.ProvidersComponent

private val logger = KotlinLogging.logger {}

class DefaultProvidersComponent(
  componentContext: ComponentContext,
  private val getProvidersUseCase: GetProvidersUseCase,
  private val setActiveProviderUseCase: SetActiveProviderUseCase,
  private val providerRepository: ProviderRepository
) : ProvidersComponent, ComponentContext by componentContext {

  private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  private val _state = MutableValue(ProvidersComponent.State())
  override val state: Value<ProvidersComponent.State> = _state

  private val _effects = MutableSharedFlow<ProvidersComponent.Effect>()
  override val effects: Flow<ProvidersComponent.Effect> = _effects

  init {
    lifecycle.doOnCreate {
      loadProviders()
    }

    lifecycle.doOnDestroy {
      componentScope.cancel()
    }
  }

  override fun onEvent(event: ProvidersComponent.Event) {
    when (event) {
      is ProvidersComponent.Event.ProviderSelected -> handleProviderSelected(event.providerId)
      is ProvidersComponent.Event.AddProvider -> handleAddProvider(event)
      is ProvidersComponent.Event.UpdateProvider -> handleUpdateProvider(event.provider)
      is ProvidersComponent.Event.DeleteProvider -> handleDeleteProvider(event.providerId)
      is ProvidersComponent.Event.ShowBottomSheet -> handleShowBottomSheet(event.provider)
      is ProvidersComponent.Event.HideBottomSheet -> handleHideBottomSheet()
    }
  }

  private fun handleProviderSelected(providerId: ProviderId) {
    logger.debug { "Selecting provider: ${providerId.value}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)
        setActiveProviderUseCase(providerId)
        logger.debug { "Successfully set active provider: ${providerId.value}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
      } catch (e: Exception) {
        logger.error(e) { "Failed to set active provider ${providerId.value}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ShowError("Failed to set active provider: ${e.message}"))
      }
    }
  }

  private fun handleAddProvider(event: ProvidersComponent.Event.AddProvider) {
    logger.debug { "Adding provider: ${event.displayName}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        val provider = AiProvider(
          id = ProviderId(java.util.UUID.randomUUID().toString()),
          displayName = event.displayName,
          model = event.model,
          apiKey = event.apiKey,
          baseUrl = event.baseUrl,
          supportsTools = event.supportsTools,
          supportsVision = event.supportsVision
        )

        providerRepository.addProvider(provider)
        logger.debug { "Successfully added provider: ${event.displayName} with ID ${provider.id.value}" }

        _state.value = _state.value.copy(
          bottomSheetState = ProvidersComponent.BottomSheetState.Hidden,
          loadingState = LoadingState.Idle
        )
        _effects.emit(ProvidersComponent.Effect.ProviderAdded)
      } catch (e: Exception) {
        logger.error(e) { "Failed to add provider ${event.displayName}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ShowError("Failed to add provider: ${e.message}"))
      }
    }
  }

  private fun handleUpdateProvider(provider: AiProvider) {
    logger.debug { "Updating provider: ${provider.displayName}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)
        providerRepository.updateProvider(provider)
        logger.debug { "Successfully updated provider: ${provider.displayName}" }
        _state.value = _state.value.copy(
          bottomSheetState = ProvidersComponent.BottomSheetState.Hidden,
          loadingState = LoadingState.Idle
        )
        _effects.emit(ProvidersComponent.Effect.ProviderUpdated)
      } catch (e: Exception) {
        logger.error(e) { "Failed to update provider ${provider.displayName}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ShowError("Failed to update provider: ${e.message}"))
      }
    }
  }

  private fun handleDeleteProvider(providerId: ProviderId) {
    logger.debug { "Deleting provider: ${providerId.value}" }
    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)
        providerRepository.deleteProvider(providerId)
        logger.debug { "Successfully deleted provider: ${providerId.value}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ProviderDeleted)
      } catch (e: Exception) {
        logger.error(e) { "Failed to delete provider ${providerId.value}: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ShowError("Failed to delete provider: ${e.message}"))
      }
    }
  }

  private fun handleShowBottomSheet(provider: AiProvider?) {
    _state.value = _state.value.copy(
      bottomSheetState = if (provider != null) {
        ProvidersComponent.BottomSheetState.Edit(provider)
      } else {
        ProvidersComponent.BottomSheetState.AddNew
      }
    )
  }

  private fun handleHideBottomSheet() {
    _state.value = _state.value.copy(
      bottomSheetState = ProvidersComponent.BottomSheetState.Hidden
    )
  }

  private fun loadProviders() {
    logger.debug { "Loading AI providers" }
    componentScope.launch {
      try {
        getProvidersUseCase().collect { providers ->
          logger.debug { "Loaded ${providers.size} providers, active: ${providers.find { it.isActive }?.displayName ?: "none"}" }
          _state.value = _state.value.copy(
            providers = providers,
            activeProvider = providers.find { it.isActive },
            loadingState = LoadingState.Idle
          )
        }
      } catch (e: Exception) {
        logger.error(e) { "Failed to load providers: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(ProvidersComponent.Effect.ShowError("Failed to load providers: ${e.message}"))
      }
    }
  }
}
