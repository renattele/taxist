package ru.renattele.taxist.core.domain.service

interface AnalyticsService {

  fun logScreenView(screenName: String, screenClass: String? = null)

  fun logEvent(eventName: String, params: Map<String, Any> = emptyMap())

  fun setUserProperty(name: String, value: String?)

  fun setUserId(userId: String?)
}
