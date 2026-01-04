package ru.renattele.taxist.feature.settings.di

import com.arkivanov.decompose.ComponentContext
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.settings.DefaultSettingsComponent
import ru.renattele.taxist.feature.settings.DefaultUnifiedSettingsComponent
import ru.renattele.taxist.feature.settings.GetServerConnectionStatusUseCase
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import ru.renattele.taxist.feature.settings.api.UnifiedSettingsComponent

fun settingsFeatureModule() = module {
  factory { GetServerConnectionStatusUseCase(mcpClientManager = get()) }

  factory { (componentContext: ComponentContext) ->
    DefaultSettingsComponent(
      componentContext = componentContext,
      getToolPreferencesUseCase = get(),
      updateToolPreferenceUseCase = get(),
      listMcpServersUseCase = get(),
      addMcpServerUseCase = get(),
      updateMcpServerUseCase = get(),
      toggleMcpServerUseCase = get(),
      deleteMcpServerUseCase = get(),
      getServerConnectionStatusUseCase = get(),
      mcpClientManager = get(),
      preferencesRepository = get()
    ) as SettingsComponent
  }

  factory { (componentContext: ComponentContext, onRerunOnboarding: () -> Unit) ->
    DefaultUnifiedSettingsComponent(
      componentContext = componentContext,
      settingsComponent = get(parameters = { parametersOf(componentContext) }),
      providersComponent = get<ProvidersComponent>(parameters = { parametersOf(componentContext) }),
      onRerunOnboarding = onRerunOnboarding
    ) as UnifiedSettingsComponent
  }
}
