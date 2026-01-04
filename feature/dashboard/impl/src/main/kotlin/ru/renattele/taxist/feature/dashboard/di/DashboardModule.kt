package ru.renattele.taxist.feature.dashboard.di

import com.arkivanov.decompose.ComponentContext
import org.koin.dsl.module
import ru.renattele.taxist.feature.dashboard.DefaultDashboardComponent
import ru.renattele.taxist.feature.dashboard.api.DashboardComponent

fun dashboardFeatureModule() = module {
  factory { (componentContext: ComponentContext, onSettings: () -> Unit) ->
    DefaultDashboardComponent(
      componentContext = componentContext,
      onSettings = onSettings
    ) as DashboardComponent
  }
}
