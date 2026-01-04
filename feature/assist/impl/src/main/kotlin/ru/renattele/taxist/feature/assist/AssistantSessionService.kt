package ru.renattele.taxist.feature.assist

import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

class AssistantSessionService : VoiceInteractionSessionService() {

  override fun onCreate() {
    super.onCreate()
    logger.info { "AssistantSessionService created" }
  }

  override fun onNewSession(args: Bundle?): VoiceInteractionSession {
    logger.info { "Creating new AssistantSession" }
    return AssistantSession(this)
  }

  override fun onDestroy() {
    logger.info { "AssistantSessionService destroyed" }
    super.onDestroy()
  }
}
