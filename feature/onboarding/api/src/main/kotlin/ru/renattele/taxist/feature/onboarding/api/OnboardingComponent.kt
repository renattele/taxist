package ru.renattele.taxist.feature.onboarding.api

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import ru.renattele.taxist.core.ui.state.LoadingState

interface OnboardingComponent : BackHandlerOwner {
  val state: Value<State>
  val effects: Flow<Effect>
  val childStack: Value<ChildStack<*, Child>>

  fun onEvent(event: Event)
  fun onBackClicked()

  sealed interface Event {
    data object NextStep : Event
    data object PreviousStep : Event
    data class ProviderNameInput(val name: String) : Event
    data class ProviderModelInput(val model: String) : Event
    data class ProviderApiKeyInput(val apiKey: String) : Event
    data class ProviderBaseUrlInput(val baseUrl: String) : Event
    data class ProviderSupportsToolsInput(val supportsTools: Boolean) : Event
    data class ProviderSupportsVisionInput(val supportsVision: Boolean) : Event
    data class PermissionResult(val permission: AndroidPermission, val granted: Boolean) : Event

    data object CompleteOnboarding : Event
  }

  sealed interface Effect {
    data object NavigateToHome : Effect
    data class ShowError(val message: String) : Effect
  }

  sealed class OnboardingStep {
    data object Welcome : OnboardingStep()
    data object ProviderSetup : OnboardingStep()
    data object Permissions : OnboardingStep()
  }

  sealed class Child {
    data class Welcome(val step: OnboardingStep.Welcome = OnboardingStep.Welcome) : Child()
    data class ProviderSetup(val step: OnboardingStep.ProviderSetup = OnboardingStep.ProviderSetup) :
      Child()

    data class Permissions(val step: OnboardingStep.Permissions = OnboardingStep.Permissions) :
      Child()
  }

  @Serializable
  sealed class Config {
    @Serializable
    data object Welcome : Config()

    @Serializable
    data object ProviderSetup : Config()

    @Serializable
    data object Permissions : Config()
  }

  enum class AndroidPermission {
    DEFAULT_ASSISTANT
  }

  data class ProviderFormData(
    val displayName: String = "",
    val model: String = "gpt-4",
    val apiKey: String = "",
    val baseUrl: String = "",
    val supportsTools: Boolean = true,
    val supportsVision: Boolean = false
  ) {
    val isValid: Boolean
      get() = displayName.isNotBlank() && model.isNotBlank() && apiKey.isNotBlank()
  }

  data class State(
    val providerForm: ProviderFormData = ProviderFormData(),
    val permissions: Map<AndroidPermission, Boolean> = mapOf(
      AndroidPermission.DEFAULT_ASSISTANT to false
    ),
    val loadingState: LoadingState = LoadingState.Idle
  ) {
    val canProceedFromProviderSetup: Boolean
      get() = providerForm.isValid

    val canProceedFromPermissions: Boolean
      get() = permissions.values.all { it }
  }
}
