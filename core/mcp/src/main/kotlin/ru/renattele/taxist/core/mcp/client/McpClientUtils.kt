package ru.renattele.taxist.core.mcp.client

import mu.KotlinLogging
import okhttp3.Interceptor
import okhttp3.Response

private val logger = KotlinLogging.logger {}

internal class DuplicatePathFixInterceptor : Interceptor {
  override fun intercept(chain: Interceptor.Chain): Response {
    val originalRequest = chain.request()
    val originalUrl = originalRequest.url

    logger.debug { "Interceptor checking URL: $originalUrl (method: ${originalRequest.method})" }

    val pathSegments = originalUrl.pathSegments.toMutableList()

    if (pathSegments.size >= 2) {
      val firstSegment = pathSegments[0]
      val secondSegment = pathSegments[1]

      logger.debug { "Path segments: first='$firstSegment', second='$secondSegment'" }

      if (firstSegment == secondSegment && firstSegment.isNotEmpty()) {
        logger.info { "🔧 Fixing duplicated path segment: $firstSegment" }
        pathSegments.removeAt(0)

        val fixedUrl = originalUrl.newBuilder()
          .encodedPath("/" + pathSegments.joinToString("/"))
          .build()

        logger.info { "🔧 Fixed URL: $fixedUrl" }
        logger.info { "🔧 Original was: $originalUrl" }

        val fixedRequest = originalRequest.newBuilder()
          .url(fixedUrl)
          .build()

        return chain.proceed(fixedRequest)
      }
    }

    logger.debug { "No URL fix needed for: $originalUrl" }
    return chain.proceed(originalRequest)
  }
}
