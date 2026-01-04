plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
}

android { namespace = "ru.renattele.taxist.core.ui" }

dependencies {
  api(projects.core.designsystem)

  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.foundation)
  implementation(libs.compose.material3)
  implementation(libs.compose.ui.tooling.preview)
  debugImplementation(libs.compose.ui.tooling)

  api(libs.decompose)
  api(libs.decompose.extensions.compose)

  api(libs.mvikotlin.core)
  api(libs.mvikotlin.main)
  api(libs.mvikotlin.extensions.coroutines)
  implementation(libs.mvikotlin.logging)

  api(libs.koin.core)
  api(libs.koin.android)
  api(libs.koin.compose)

  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)

  api(libs.coroutines.core)
  api(libs.coroutines.android)
}
