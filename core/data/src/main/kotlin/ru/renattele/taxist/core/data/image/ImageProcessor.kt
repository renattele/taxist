package ru.renattele.taxist.core.data.image

import android.graphics.Bitmap

/**
 * Service for processing and storing images.
 * Handles bitmap encoding, file storage, and cache management.
 */
interface ImageProcessor {
  /**
   * Saves a bitmap to cache with optional resizing.
   *
   * @param bitmap The bitmap to save
   * @param prefix Optional prefix for the cached file name
   * @return File URI string (file://...) or empty string on error
   */
  suspend fun saveBitmapToCache(bitmap: Bitmap, prefix: String = "screenshot"): String

  /**
   * Converts a file URI to a base64-encoded data URI for AI vision APIs.
   *
   * @param fileUri The file:// URI string
   * @return Base64 data URI (data:image/jpeg;base64,...) or null on error
   */
  suspend fun fileUriToBase64DataUri(fileUri: String): String?

  /**
   * Cleans up old cached image files.
   * Keeps only files from the last 24 hours.
   */
  suspend fun cleanupOldCache()
}
