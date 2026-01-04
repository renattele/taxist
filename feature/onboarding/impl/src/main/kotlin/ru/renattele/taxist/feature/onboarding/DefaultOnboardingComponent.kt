package ru.renattele.taxist.feature.onboarding

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DelicateDecomposeApi
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId
import ru.renattele.taxist.core.ui.state.LoadingState
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent.AndroidPermission
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent.OnboardingStep
import java.util.UUID

private val logger = KotlinLogging.logger {}

@OptIn(DelicateDecomposeApi::class)
class DefaultOnboardingComponent(
  componentContext: ComponentContext,
  private val preferencesRepository: PreferencesRepository,
  private val providerRepository: ProviderRepository,
  private val onComplete: () -> Unit
) : OnboardingComponent, ComponentContext by componentContext {

  private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  private val navigation = StackNavigation<OnboardingComponent.Config>()

  override val childStack: Value<ChildStack<*, OnboardingComponent.Child>> =
    childStack(
      source = navigation,
      serializer = OnboardingComponent.Config.serializer(),
      initialConfiguration = OnboardingComponent.Config.Welcome,
      handleBackButton = true,
      childFactory = ::createChild
    )

  private val _state = MutableValue(OnboardingComponent.State())
  override val state: Value<OnboardingComponent.State> = _state

  private val _effects = MutableSharedFlow<OnboardingComponent.Effect>()
  override val effects: Flow<OnboardingComponent.Effect> = _effects

  init {
    logger.info { "OnboardingComponent initialized" }

    lifecycle.doOnDestroy {
      componentScope.cancel()
    }
  }

  private fun createChild(
    config: OnboardingComponent.Config,
    @Suppress("UNUSED_PARAMETER") componentContext: ComponentContext
  ): OnboardingComponent.Child =
    when (config) {
      is OnboardingComponent.Config.Welcome -> OnboardingComponent.Child.Welcome()
      is OnboardingComponent.Config.ProviderSetup -> OnboardingComponent.Child.ProviderSetup()
      is OnboardingComponent.Config.Permissions -> OnboardingComponent.Child.Permissions()
    }

  override fun onBackClicked() {
    navigation.pop()
  }

  override fun onEvent(event: OnboardingComponent.Event) {
    when (event) {
      is OnboardingComponent.Event.NextStep -> handleNextStep()
      is OnboardingComponent.Event.PreviousStep -> handlePreviousStep()
      is OnboardingComponent.Event.ProviderNameInput -> handleProviderNameInput(event.name)
      is OnboardingComponent.Event.ProviderModelInput -> handleProviderModelInput(event.model)
      is OnboardingComponent.Event.ProviderApiKeyInput -> handleProviderApiKeyInput(event.apiKey)
      is OnboardingComponent.Event.ProviderBaseUrlInput -> handleProviderBaseUrlInput(event.baseUrl)
      is OnboardingComponent.Event.ProviderSupportsToolsInput -> handleProviderSupportsToolsInput(
        event.supportsTools
      )

      is OnboardingComponent.Event.ProviderSupportsVisionInput -> handleProviderSupportsVisionInput(
        event.supportsVision
      )

      is OnboardingComponent.Event.PermissionResult -> handlePermissionResult(
        event.permission,
        event.granted
      )

      is OnboardingComponent.Event.CompleteOnboarding -> handleCompleteOnboarding()
    }
  }

  private fun getCurrentStep(): OnboardingStep =
    when (childStack.value.active.instance) {
      is OnboardingComponent.Child.Welcome -> OnboardingStep.Welcome
      is OnboardingComponent.Child.ProviderSetup -> OnboardingStep.ProviderSetup
      is OnboardingComponent.Child.Permissions -> OnboardingStep.Permissions
    }

  private fun handleNextStep() {
    val currentState = _state.value
    val currentStep = getCurrentStep()

    when (currentStep) {
      is OnboardingStep.Welcome -> {
        logger.debug { "Moving from Welcome to ProviderSetup" }
        navigation.push(OnboardingComponent.Config.ProviderSetup)
      }

      is OnboardingStep.ProviderSetup -> {
        if (!currentState.providerForm.isValid) {
          logger.warn { "Cannot proceed from ProviderSetup: form is invalid" }
          return
        }

        logger.debug { "Saving provider and moving to Permissions" }
        saveProvider()
      }

      is OnboardingStep.Permissions -> {
        if (!currentState.canProceedFromPermissions) {
          logger.warn { "Cannot proceed from Permissions: not all permissions granted" }
          return
        }

        logger.debug { "Permissions granted, completing onboarding" }
        handleCompleteOnboarding()
      }
    }
  }

  private fun handlePreviousStep() {
    navigation.pop()
  }

  private fun handleProviderNameInput(name: String) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(displayName = name)
    )
  }

  private fun handleProviderModelInput(model: String) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(model = model)
    )
  }

  private fun handleProviderApiKeyInput(apiKey: String) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(apiKey = apiKey)
    )
  }

  private fun handleProviderBaseUrlInput(baseUrl: String) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(baseUrl = baseUrl)
    )
  }

  private fun handleProviderSupportsToolsInput(supportsTools: Boolean) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(supportsTools = supportsTools)
    )
  }

  private fun handleProviderSupportsVisionInput(supportsVision: Boolean) {
    _state.value = _state.value.copy(
      providerForm = _state.value.providerForm.copy(supportsVision = supportsVision)
    )
  }

  private fun handlePermissionResult(permission: AndroidPermission, granted: Boolean) {
    logger.debug { "Permission $permission result: $granted" }
    _state.value = _state.value.copy(
      permissions = _state.value.permissions + (permission to granted)
    )
  }

  private fun handleCompleteOnboarding() {
    logger.info { "Completing onboarding" }

    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        preferencesRepository.setOnboardingCompleted(true)

        logger.info { "Onboarding marked as completed" }

        _state.value = _state.value.copy(loadingState = LoadingState.Idle)

        onComplete()
      } catch (e: Exception) {
        logger.error(e) { "Failed to complete onboarding: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(OnboardingComponent.Effect.ShowError("Failed to complete onboarding: ${e.message}"))
      }
    }
  }

  private fun saveProvider() {
    val form = _state.value.providerForm

    logger.debug { "Saving provider: ${form.displayName}" }

    componentScope.launch {
      try {
        _state.value = _state.value.copy(loadingState = LoadingState.Loading)

        val providerId = ProviderId(UUID.randomUUID().toString())
        val provider = AiProvider(
          id = providerId,
          displayName = form.displayName,
          model = form.model,
          apiKey = form.apiKey,
          baseUrl = form.baseUrl.takeIf { it.isNotBlank() },
          isActive = false,
          supportsTools = form.supportsTools,
          supportsVision = form.supportsVision
        )

        providerRepository.addProvider(provider)

        providerRepository.setActiveProvider(providerId)

        logger.info { "Provider saved and activated: ${provider.displayName}" }

        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        navigation.push(OnboardingComponent.Config.Permissions)
      } catch (e: Exception) {
        logger.error(e) { "Failed to save provider: ${e.message}" }
        _state.value = _state.value.copy(loadingState = LoadingState.Idle)
        _effects.emit(OnboardingComponent.Effect.ShowError("Failed to save provider: ${e.message}"))
      }
    }
  }
}
