plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.kotlin.serialization)
}

android {
  namespace = "ru.renattele.taxist.core.common"
  buildFeatures {
    buildConfig = true
  }
}

dependencies {
  api(libs.coroutines.core)
  api(libs.serialization.json)
  implementation(libs.androidx.core.ktx)

  implementation(projects.core.model)
  implementation(libs.koin.android)
}
