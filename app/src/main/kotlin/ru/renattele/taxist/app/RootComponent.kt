package ru.renattele.taxist.app

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DelicateDecomposeApi
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import kotlinx.serialization.Serializable
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf
import ru.renattele.taxist.core.domain.service.AnalyticsService
import ru.renattele.taxist.feature.dashboard.api.DashboardComponent
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.settings.api.UnifiedSettingsComponent

interface RootComponent : BackHandlerOwner {
  val childStack: Value<ChildStack<*, Child>>

  fun navigateToDashboard()
  fun navigateToProviders()
  fun navigateToSettings()
  fun navigateToOnboarding()
  fun navigateBack()

  sealed class Child {
    data class OnboardingChild(val component: OnboardingComponent) : Child()
    data class DashboardChild(val component: DashboardComponent) : Child()
    data class ProvidersChild(val component: ProvidersComponent) : Child()
    data class SettingsChild(val component: UnifiedSettingsComponent) : Child()
  }
}

class DefaultRootComponent(
  componentContext: ComponentContext,
  initialConfiguration: Config = Config.Dashboard
) : RootComponent, ComponentContext by componentContext, KoinComponent {

  private val navigation = StackNavigation<Config>()
  private val analyticsService: AnalyticsService = get()

  override val childStack: Value<ChildStack<*, RootComponent.Child>> =
    childStack(
      source = navigation,
      serializer = Config.serializer(),
      initialConfiguration = initialConfiguration,
      handleBackButton = true,
      childFactory = ::createChild
    )

  @OptIn(DelicateDecomposeApi::class)
  override fun navigateToDashboard() {
    navigation.push(Config.Dashboard)
  }

  @OptIn(DelicateDecomposeApi::class)
  override fun navigateToProviders() {
    navigation.push(Config.Providers)
  }

  @OptIn(DelicateDecomposeApi::class)
  override fun navigateToSettings() {
    navigation.push(Config.Settings)
  }

  @OptIn(DelicateDecomposeApi::class)
  override fun navigateToOnboarding() {
    navigation.push(Config.Onboarding)
  }

  override fun navigateBack() {
    navigation.pop()
  }

  private fun createChild(
    config: Config,
    componentContext: ComponentContext
  ): RootComponent.Child {
    analyticsService.logScreenView(config.name, "RootComponent")
    return when (config) {
      is Config.Onboarding -> RootComponent.Child.OnboardingChild(
        component = get(parameters = {
          parametersOf(
            componentContext,
            { navigation.replaceAll(Config.Dashboard) }
          )
        })
      )

      is Config.Dashboard -> RootComponent.Child.DashboardChild(
        component = get(parameters = {
          parametersOf(
            componentContext,
            { navigateToSettings() }
          )
        })
      )

      is Config.Providers -> RootComponent.Child.ProvidersChild(
        component = get(parameters = { parametersOf(componentContext) })
      )

      is Config.Settings -> RootComponent.Child.SettingsChild(
        component = get(parameters = {
          parametersOf(
            componentContext,
            { navigateToOnboarding() }
          )
        })
      )
    }
  }

  @Serializable
  sealed class Config {
    abstract val name: String

    @Serializable
    data object Onboarding : Config() {
      override val name: String = "Onboarding"
    }

    @Serializable
    data object Dashboard : Config() {
      override val name: String = "Dashboard"
    }

    @Serializable
    data object Providers : Config() {
      override val name: String = "Providers"
    }

    @Serializable
    data object Settings : Config() {
      override val name: String = "Settings"
    }
  }
}
