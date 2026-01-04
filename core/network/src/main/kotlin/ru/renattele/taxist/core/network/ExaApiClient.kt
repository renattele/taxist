package ru.renattele.taxist.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import ru.renattele.taxist.core.common.AppJson
import ru.renattele.taxist.core.model.ExaSearchRequest
import ru.renattele.taxist.core.model.ExaSearchResponse

class ExaApiClient(private val apiKey: String) {

  private val client = HttpClient(OkHttp) {
    install(ContentNegotiation) {
      json(AppJson)
    }

    install(Logging) {
      level = LogLevel.INFO
    }

    defaultRequest {
      url(BASE_URL)
      header("x-api-key", apiKey)
      contentType(ContentType.Application.Json)
    }
  }

  suspend fun search(request: ExaSearchRequest): ExaSearchResponse {
    return client.post("/search") {
      setBody(request)
    }.body()
  }

  fun close() {
    client.close()
  }

  companion object {
    private const val BASE_URL = "https://api.exa.ai"
  }
}
