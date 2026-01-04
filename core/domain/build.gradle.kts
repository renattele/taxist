plugins {
  alias(libs.plugins.convention.kotlin.jvm)
}

dependencies {
  api(projects.core.model)

  api(libs.coroutines.core)

  api(libs.koog.agents)

  implementation(libs.kotlin.logging)

  testImplementation(projects.core.testing)
}
