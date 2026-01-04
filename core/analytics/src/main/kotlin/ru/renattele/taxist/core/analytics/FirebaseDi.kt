package ru.renattele.taxist.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.renattele.taxist.core.domain.service.AnalyticsService
import ru.renattele.taxist.core.model.app.ApplicationConfig

fun analyticsModule(): Module = module {
  single { FirebaseAnalytics.getInstance(androidContext()) }
  single { FirebaseAnalyticsService(get()) } bind AnalyticsService::class
  single {
    FirebaseApplicationConfig(
      androidContext()
    )
  } bind ApplicationConfig::class
}
