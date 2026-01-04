plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.kotlin.ksp)
}

android {
  namespace = "ru.renattele.taxist.core.database"
}

dependencies {
  api(projects.core.model)
  implementation(projects.core.domain)

  api(libs.room.runtime)
  api(libs.room.ktx)
  ksp(libs.room.compiler)

  implementation(libs.coroutines.core)
  implementation(libs.coroutines.android)
  implementation(libs.serialization.json)

  implementation(libs.koin.core)
  implementation(libs.koin.android)
}
