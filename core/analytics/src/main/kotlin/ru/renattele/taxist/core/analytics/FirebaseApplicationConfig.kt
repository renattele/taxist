package ru.renattele.taxist.core.analytics

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import ru.renattele.taxist.core.model.app.ApplicationConfig

class FirebaseApplicationConfig(
  private val context: Context
) : ApplicationConfig {
  override fun configure() {
    FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(true)

    FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true

    FirebasePerformance.getInstance().isPerformanceCollectionEnabled = true
  }
}
