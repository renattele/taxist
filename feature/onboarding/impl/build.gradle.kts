plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
}

android {
  namespace = "ru.renattele.taxist.feature.onboarding.impl"
}

dependencies {
  implementation(projects.feature.onboarding.api)
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.ui)

  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.material3)
  implementation(libs.compose.material.icons.extended)
  implementation(libs.compose.foundation)
  implementation(libs.compose.ui.tooling.preview)
  debugImplementation(libs.compose.ui.tooling)

  implementation(libs.decompose)
  implementation(libs.decompose.extensions.compose)

  implementation(libs.koin.android)
  implementation(libs.koin.compose)

  implementation(libs.coroutines.android)
  implementation(libs.kotlin.logging)

  implementation(libs.accompanist.permissions)
  implementation(projects.core.common)
}
