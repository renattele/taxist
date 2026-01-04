plugins {
  alias(libs.plugins.convention.android.library)
}

android { namespace = "ru.renattele.taxist.core.analytics" }

dependencies {
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(libs.koin.android)

  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.analytics)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.perf)
}
