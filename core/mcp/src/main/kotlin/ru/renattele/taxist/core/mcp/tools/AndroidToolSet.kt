package ru.renattele.taxist.core.mcp.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.serialization.Serializable
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

@LLMDescription(
  "Android device tools. ALWAYS use these when relevant - the user expects you to interact with their device. " +
    "Use when discussing device info, apps, or to launch apps. NOT for Android development questions."
)
class AndroidToolSet(
  private val context: Context
) : ToolSet {

  @Tool
  @LLMDescription(
    "Get device specs. Call this whenever device info is relevant to the conversation or user shows a screenshot " +
      "asking about their device."
  )
  fun getDeviceInfo(): DeviceInfo {
    logger.debug { "Getting device information" }
    return DeviceInfo(
      manufacturer = Build.MANUFACTURER,
      model = Build.MODEL,
      osVersion = Build.VERSION.RELEASE,
      sdkInt = Build.VERSION.SDK_INT
    )
  }

  @Tool
  @LLMDescription(
    "List installed apps. Call this when user mentions apps, shows app screenshots, asks about apps, " +
      "or before launching an app to find its package name."
  )
  fun getInstalledApps(): List<AppInfo> {
    logger.debug { "Getting installed apps" }

    return try {
      val pm = context.packageManager
      val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)

      packages
        .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
        .map { appInfo ->
          AppInfo(
            packageName = appInfo.packageName,
            name = try {
              pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
              appInfo.packageName
            },
            isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
          )
        }
        .sortedBy { it.name }
    } catch (e: SecurityException) {
      logger.error(e) { "Permission denied for getting installed apps" }
      emptyList()
    } catch (e: Exception) {
      logger.error(e) { "Failed to get installed apps" }
      emptyList()
    }
  }

  @Tool
  @LLMDescription(
    "Launch an app. ALWAYS call this when user wants to open/launch/start an app. " +
      "Call getInstalledApps first if you don't know the package name."
  )
  fun openApp(
    @LLMDescription("Exact package name (e.g., com.android.chrome).")
    packageName: String
  ): AppLaunchResult {
    logger.debug { "Launching app: $packageName" }
    return try {
      val intent = context.packageManager.getLaunchIntentForPackage(packageName)
      if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        AppLaunchResult(
          success = true,
          message = "Successfully launched $packageName"
        )
      } else {
        AppLaunchResult(
          success = false,
          message = "No launch intent found for $packageName"
        )
      }
    } catch (e: Exception) {
      logger.error(e) { "Failed to launch app $packageName" }
      AppLaunchResult(
        success = false,
        message = "Error: ${e.message}"
      )
    }
  }
}

@Serializable
data class DeviceInfo(
  val manufacturer: String,
  val model: String,
  val osVersion: String,
  val sdkInt: Int
)

@Serializable
data class AppInfo(
  val packageName: String,
  val name: String,
  val isSystemApp: Boolean
)

@Serializable
data class AppLaunchResult(
  val success: Boolean,
  val message: String
)
