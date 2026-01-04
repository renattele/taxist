package ru.renattele.taxist.feature.providers.di

import com.arkivanov.decompose.ComponentContext
import org.koin.dsl.module
import ru.renattele.taxist.feature.providers.DefaultProvidersComponent
import ru.renattele.taxist.feature.providers.api.ProvidersComponent

fun providersFeatureModule() = module {
  factory { (componentContext: ComponentContext) ->
    DefaultProvidersComponent(
      componentContext = componentContext,
      getProvidersUseCase = get(),
      setActiveProviderUseCase = get(),
      providerRepository = get()
    ) as ProvidersComponent
  }
}
