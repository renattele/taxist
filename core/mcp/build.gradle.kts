plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.kotlin.serialization)
}

android {
  namespace = "ru.renattele.taxist.core.mcp"
}

dependencies {
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.common)
  implementation(projects.core.network)

  implementation(libs.koog.agents)

  implementation(libs.coroutines.android)

  implementation(libs.koin.android)
  implementation(libs.kotlin.logging)

  implementation(libs.ktor.client.core)
  implementation(libs.ktor.client.okhttp)
  implementation(libs.ktor.client.logging)
  implementation(libs.ktor.client.content.negotiation)
  implementation(libs.ktor.serialization.kotlinx.json)

  implementation(libs.serialization.json)
}
