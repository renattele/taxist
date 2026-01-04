plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.android.compose)
}

android {
  namespace = "ru.renattele.taxist.feature.assist.impl"
}

dependencies {
  implementation(projects.feature.assist.api)
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.data)
  implementation(projects.core.ui)
  implementation(projects.core.common)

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
  implementation(libs.androidx.core.ktx)

  implementation(libs.compose.markdown)

  implementation(libs.coil.compose)

  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
  implementation(libs.androidx.savedstate.ktx)
  implementation(libs.activity.compose)
}
