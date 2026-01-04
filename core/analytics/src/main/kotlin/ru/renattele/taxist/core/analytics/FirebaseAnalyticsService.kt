package ru.renattele.taxist.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ru.renattele.taxist.core.domain.service.AnalyticsService

class FirebaseAnalyticsService(
  private val analytics: FirebaseAnalytics
) : AnalyticsService {

  override fun logScreenView(screenName: String, screenClass: String?) {
    val bundle = Bundle().apply {
      putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
      screenClass?.let { putString(FirebaseAnalytics.Param.SCREEN_CLASS, it) }
    }
    analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
  }

  override fun logEvent(eventName: String, params: Map<String, Any>) {
    val bundle = Bundle().apply {
      params.forEach { (key, value) ->
        when (value) {
          is String -> putString(key, value)
          is Long -> putLong(key, value)
          is Double -> putDouble(key, value)
          is Int -> putInt(key, value)
          is Float -> putFloat(key, value)
          is Boolean -> putBoolean(key, value)
          else -> putString(key, value.toString())
        }
      }
    }
    analytics.logEvent(eventName, bundle)
  }

  override fun setUserProperty(name: String, value: String?) {
    analytics.setUserProperty(name, value)
  }

  override fun setUserId(userId: String?) {
    analytics.setUserId(userId)
  }
}
