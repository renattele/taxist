plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
  alias(libs.plugins.convention.kotlin.serialization)
}

android {
  namespace = "ru.renattele.taxist.feature.onboarding.api"
}

dependencies {
  api(projects.core.model)
  api(projects.core.ui)

  implementation(libs.decompose)
  implementation(libs.decompose.extensions.compose)
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
}
