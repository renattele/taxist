plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.kotlin.serialization)
}

android {
  namespace = "ru.renattele.taxist.core.data"
}

dependencies {
  api(projects.core.common)
  api(projects.core.model)
  api(projects.core.domain)
  api(projects.core.database)
  api(projects.core.datastore)

  implementation(libs.coroutines.core)
  implementation(libs.coroutines.android)

  implementation(libs.serialization.json)

  implementation(libs.koin.core)
  implementation(libs.koin.android)
}
