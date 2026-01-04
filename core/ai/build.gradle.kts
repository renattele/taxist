plugins {
  alias(libs.plugins.convention.android.library)
  alias(libs.plugins.convention.kotlin.serialization)
}

android { namespace = "ru.renattele.taxist.core.ai" }

dependencies {
  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.common)
  implementation(libs.coroutines.android)

  implementation(libs.koog.agents)

  implementation(libs.koin.android)
  implementation(libs.kotlin.logging)
}
