plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
}

android {
  namespace = "ru.renattele.taxist.feature.settings.impl"
}

dependencies {
  implementation(projects.feature.settings.api)
  implementation(projects.feature.providers.api)
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.mcp)
  implementation(projects.core.ui)
  implementation(projects.core.common)

  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.material3)
  implementation(libs.compose.foundation)
  implementation(libs.compose.material.icons.extended)

  implementation(libs.decompose)
  implementation(libs.decompose.extensions.compose)
  implementation(libs.koin.android)
  implementation(libs.koin.compose)
  implementation(libs.coroutines.android)
  implementation(libs.kotlin.logging)

  testImplementation(projects.core.testing)
}
