plugins {
  alias(libs.plugins.convention.android.library)
}

android {
  namespace = "ru.renattele.taxist.core.datastore"
}

dependencies {
  api(projects.core.model)
  implementation(projects.core.domain)

  api(libs.datastore.preferences)

  implementation(libs.coroutines.core)
  implementation(libs.coroutines.android)

  implementation(libs.koin.core)
  implementation(libs.koin.android)
}
