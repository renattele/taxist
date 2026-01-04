package ru.renattele.taxist.feature.assist

import android.os.Bundle
import android.service.voice.VoiceInteractionService
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

class AssistantService : VoiceInteractionService() {

  override fun onCreate() {
    super.onCreate()
    logger.info { "AssistantService created" }
  }

  override fun onReady() {
    super.onReady()
    logger.info { "AssistantService ready to receive requests" }
  }

  override fun onShutdown() {
    logger.info { "AssistantService shutting down" }
    super.onShutdown()
  }

  override fun onLaunchVoiceAssistFromKeyguard() {
    logger.info { "AssistantService launched from keyguard" }
    super.onLaunchVoiceAssistFromKeyguard()
  }

  override fun showSession(args: Bundle?, flags: Int) {
    logger.info { "AssistantService showSession called with flags: $flags" }
    super.showSession(args, flags)
  }
}
