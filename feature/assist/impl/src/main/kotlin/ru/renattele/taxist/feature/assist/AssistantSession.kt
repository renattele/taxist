package ru.renattele.taxist.feature.assist

import android.app.assist.AssistContent
import android.app.assist.AssistStructure
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.view.View
import androidx.activity.setViewTreeOnBackPressedDispatcherOwner
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mu.KotlinLogging
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import ru.renattele.taxist.core.data.image.ImageProcessor
import ru.renattele.taxist.core.designsystem.theme.TaxistTheme
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.domain.service.AiService
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider

private val logger = KotlinLogging.logger {}

class AssistantSession(
  context: Context
) : VoiceInteractionSession(context), KoinComponent {

  private val providerRepository: ProviderRepository by inject()
  private val aiService: AiService by inject()
  private val toolRegistryProvider: ToolRegistryProvider by inject()
  private val preferencesRepository: PreferencesRepository by inject()
  private val imageProcessor: ImageProcessor by inject()

  private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
  private val lifecycleOwner = AssistantLifecycleOwner()

  private var lastScreenshotUri: String? = null

  private val component: DefaultAssistComponent by lazy {
    DefaultAssistComponent(
      providerRepository = providerRepository,
      aiService = aiService,
      toolRegistryProvider = toolRegistryProvider,
      preferencesRepository = preferencesRepository,
      onCloseSession = ::closeSession,
      onRequestScreenshot = ::reattachScreenshot
    )
  }

  private fun reattachScreenshot() {
    lastScreenshotUri?.let { uri ->
      component.setScreenshot(uri)
      logger.debug { "Re-attached screenshot: $uri" }
    }
  }

  private fun closeSession() {
    sessionScope.launch {
      component.setVisible(false)
      delay(250)
      hide()
    }
  }

  private var capturedScreenshot: Bitmap? = null

  override fun onCreateContentView(): View {
    logger.info { "Creating assistant content view" }

    return ComposeView(context).apply {
      setViewTreeLifecycleOwner(lifecycleOwner)
      setViewTreeViewModelStoreOwner(lifecycleOwner)
      setViewTreeSavedStateRegistryOwner(lifecycleOwner)
      setViewTreeOnBackPressedDispatcherOwner(lifecycleOwner)

      setContent {
        TaxistTheme {
          AssistantScreen(component = component)
        }
      }
    }
  }

  override fun onCreate() {
    super.onCreate()
    logger.info { "AssistantSession created" }
    lifecycleOwner.onCreate()
  }

  override fun onShow(args: Bundle?, showFlags: Int) {
    super.onShow(args, showFlags)
    logger.debug { "AssistantSession shown with flags: $showFlags" }


    window?.window?.let { w ->

    @Suppress("DEPRECATION")
      w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
      w.addFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)

      w.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
      WindowCompat.setDecorFitsSystemWindows(w, false)
      @Suppress("DEPRECATION")
      w.statusBarColor = android.graphics.Color.TRANSPARENT
      @Suppress("DEPRECATION")
      w.navigationBarColor = android.graphics.Color.TRANSPARENT
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        @Suppress("DEPRECATION")
        w.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        @Suppress("DEPRECATION")
        w.isNavigationBarContrastEnforced = false
        @Suppress("DEPRECATION")
        w.isStatusBarContrastEnforced = false
      }

      WindowInsetsControllerCompat(w, w.decorView).apply {
        isAppearanceLightNavigationBars = false
        isAppearanceLightStatusBars = false
      }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      window?.onBackInvokedDispatcher?.let { systemDispatcher ->
        lifecycleOwner.onBackPressedDispatcher.setOnBackInvokedDispatcher(systemDispatcher)
        logger.debug { "Connected OnBackPressedDispatcher to system OnBackInvokedDispatcher" }
      }
    }

    lifecycleOwner.onStart()
    lifecycleOwner.onResume()

    sessionScope.launch {
      val activeProvider = providerRepository.getActiveProvider()
      component.setSupportsVision(activeProvider?.supportsVision ?: false)
      logger.debug { "Active provider vision support: ${activeProvider?.supportsVision}" }

      delay(50)
      component.setVisible(true)
    }
  }

  override fun onHide() {
    logger.debug { "AssistantSession hiding" }
    component.setVisible(false)
    lifecycleOwner.onPause()
    lifecycleOwner.onStop()
    super.onHide()
  }

  override fun onDestroy() {
    logger.info { "AssistantSession destroyed" }
    lifecycleOwner.onDestroy()
    component.destroy()
    capturedScreenshot?.recycle()
    capturedScreenshot = null
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      imageProcessor.cleanupOldCache()
    }
    sessionScope.cancel()
    super.onDestroy()
  }

  @Deprecated("Deprecated in Java")
  override fun onHandleAssist(
    data: Bundle?,
    structure: AssistStructure?,
    content: AssistContent?
  ) {
    logger.debug { "onHandleAssist: structure=${structure != null}, content=${content != null}" }
  }

  override fun onHandleScreenshot(screenshot: Bitmap?) {
    logger.debug { "onHandleScreenshot: ${screenshot?.width}x${screenshot?.height}" }
    capturedScreenshot?.recycle()
    capturedScreenshot = screenshot

    if (screenshot != null) {
      sessionScope.launch(Dispatchers.IO) {
        try {
          val uri = imageProcessor.saveBitmapToCache(screenshot)
          lastScreenshotUri = uri
          component.setScreenshot(uri)
          logger.debug { "Screenshot saved: $uri" }
        } catch (e: Exception) {
          logger.error(e) { "Failed to save screenshot" }
          lastScreenshotUri = null
          component.setScreenshot(null)
        }
      }
    } else {
      lastScreenshotUri = null
      component.setScreenshot(null)
    }
  }
}
