plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
}

android {
  namespace = "ru.renattele.taxist.core.designsystem"
}

dependencies {
  implementation(platform(libs.compose.bom))
  api(libs.compose.ui)
  api(libs.compose.foundation)
  api(libs.compose.material3)
  api(libs.compose.material.icons.extended)
  api(libs.compose.animation)
  implementation(libs.compose.ui.tooling.preview)
  debugImplementation(libs.compose.ui.tooling)

  implementation(libs.androidx.lifecycle.runtime.ktx)
}
