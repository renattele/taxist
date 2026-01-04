package ru.renattele.taxist.core.data.image

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ImageProcessorImpl(
  private val context: Context
) : ImageProcessor {

  override suspend fun saveBitmapToCache(bitmap: Bitmap, prefix: String): String =
    withContext(Dispatchers.IO) {
      try {
        val resizedBitmap = resizeBitmapIfNeeded(bitmap)

        val timestamp = System.currentTimeMillis()
        val fileName = "${prefix}_${timestamp}.jpg"
        val file = File(context.cacheDir, fileName)

        try {
          file.outputStream().use { out ->
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
          }

          "file://${file.absolutePath}"
        } finally {
          if (resizedBitmap != bitmap) {
            resizedBitmap.recycle()
          }
        }
      } catch (e: Exception) {
        ""
      }
    }

  override suspend fun fileUriToBase64DataUri(fileUri: String): String? =
    withContext(Dispatchers.IO) {
      try {
        val file = File(fileUri.removePrefix("file://"))

        if (!file.exists() || !file.canRead()) {
          return@withContext null
        }

        val bytes = file.readBytes()
        if (bytes.isEmpty()) {
          return@withContext null
        }

        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        "data:image/jpeg;base64,$base64"
      } catch (e: Exception) {
        null
      }
    }

  override suspend fun cleanupOldCache(): Unit =
    withContext(Dispatchers.IO) {
      try {
        val now = System.currentTimeMillis()
        val cutoffTime = now - CACHE_TTL_MS

        context.cacheDir.listFiles { file ->
          file.name.startsWith("screenshot_") && file.lastModified() < cutoffTime
        }?.forEach { it.delete() }
      } catch (_: Exception) {
      }
    }

  private fun resizeBitmapIfNeeded(bitmap: Bitmap): Bitmap {
    if (bitmap.width <= MAX_IMAGE_DIMENSION && bitmap.height <= MAX_IMAGE_DIMENSION) {
      return bitmap
    }

    val scale = MAX_IMAGE_DIMENSION.toFloat() / maxOf(bitmap.width, bitmap.height)
    val newWidth = (bitmap.width * scale).toInt()
    val newHeight = (bitmap.height * scale).toInt()

    return bitmap.scale(newWidth, newHeight)
  }

  private companion object {
    const val MAX_IMAGE_DIMENSION = 2048
    const val JPEG_QUALITY = 90
    const val CACHE_TTL_MS = 24 * 60 * 60 * 1000L // 24 hours
  }
}
