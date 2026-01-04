package ru.renattele.taxist.feature.onboarding.di

import com.arkivanov.decompose.ComponentContext
import org.koin.dsl.module
import ru.renattele.taxist.feature.onboarding.DefaultOnboardingComponent
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent

fun onboardingFeatureModule() = module {
  factory { (componentContext: ComponentContext, onComplete: () -> Unit) ->
    DefaultOnboardingComponent(
      componentContext = componentContext,
      preferencesRepository = get(),
      providerRepository = get(),
      onComplete = onComplete
    ) as OnboardingComponent
  }
}
