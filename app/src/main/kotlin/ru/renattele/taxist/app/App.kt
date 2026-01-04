package ru.renattele.taxist.app

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import ru.renattele.taxist.app.di.useCaseModule
import ru.renattele.taxist.core.ai.di.platformAiModule
import ru.renattele.taxist.core.analytics.analyticsModule
import ru.renattele.taxist.core.data.di.dataModule
import ru.renattele.taxist.core.mcp.di.mcpModule
import ru.renattele.taxist.core.model.app.ApplicationConfig
import ru.renattele.taxist.feature.dashboard.di.dashboardFeatureModule
import ru.renattele.taxist.feature.onboarding.di.onboardingFeatureModule
import ru.renattele.taxist.feature.providers.di.providersFeatureModule
import ru.renattele.taxist.feature.settings.di.settingsFeatureModule


class App : Application() {
  override fun onCreate() {
    super.onCreate()

    val modules = listOf(
      platformAiModule(),

      dataModule(applicationContext),

      useCaseModule(),
      mcpModule,

      dashboardFeatureModule(),
      providersFeatureModule(),
      onboardingFeatureModule(),
      settingsFeatureModule(),
      analyticsModule()
    )

    startKoin {
      androidContext(this@App)
      modules(modules)
    }

    val koin = GlobalContext.get()
    val configs: List<ApplicationConfig> = koin.getAll()
    configs.forEach { it.configure() }
  }
}
