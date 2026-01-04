package ru.renattele.taxist.core.mcp.client

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import io.modelcontextprotocol.kotlin.sdk.client.SseClientTransport
import io.modelcontextprotocol.kotlin.sdk.client.StreamableHttpClientTransport
import mu.KotlinLogging
import ru.renattele.taxist.core.common.AppJson

private val logger = KotlinLogging.logger {}

interface McpTransportFactory {
  fun createSseTransport(url: String, headers: Map<String, String>?): SseClientTransport
  fun createStreamableHttpTransport(
    url: String,
    headers: Map<String, String>?
  ): StreamableHttpClientTransport
}

internal class McpTransportFactoryImpl : McpTransportFactory {
  override fun createSseTransport(
    url: String,
    headers: Map<String, String>?
  ): SseClientTransport {
    val headerCount = headers?.size ?: 0
    logger.info { "Creating SSE transport for $url (with $headerCount custom headers)" }

    val client = HttpClient(OkHttp) {
      engine {
        addInterceptor(DuplicatePathFixInterceptor())

        config {
          connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
          readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
          writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        }
      }

      install(SSE) {
        showCommentEvents()
        showRetryEvents()
      }

      install(ContentNegotiation) {
        json(AppJson)
      }

      install(Logging) {
        level = LogLevel.ALL
      }

      if (!headers.isNullOrEmpty()) {
        install(DefaultRequest) {
          headers.forEach { (key, value) ->
            header(key, value)
            logger.debug {
              "Added header: $key = ${
                if (key.contains("auth", ignoreCase = true) ||
                  key.contains("token", ignoreCase = true)
                ) "***" else value
              }"
            }
          }
        }
      }
    }

    return SseClientTransport(client, url)
  }

  override fun createStreamableHttpTransport(
    url: String,
    headers: Map<String, String>?
  ): StreamableHttpClientTransport {
    logger.info { "Creating Streamable HTTP transport for $url" }

    val client = HttpClient(OkHttp) {
      install(SSE) {
        showCommentEvents()
        showRetryEvents()
      }

      install(ContentNegotiation) {
        json(AppJson)
      }

      install(Logging) {
        level = LogLevel.ALL
      }

      if (!headers.isNullOrEmpty()) {
        install(DefaultRequest) {
          headers.forEach { (key, value) ->
            header(key, value)
            logger.debug {
              "Added header: $key = ${
                if (key.contains("auth", ignoreCase = true) ||
                  key.contains("token", ignoreCase = true)
                ) "***" else value
              }"
            }
          }
        }
      }
    }

    return StreamableHttpClientTransport(client, url)
  }
}
