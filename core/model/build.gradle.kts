plugins {
  alias(libs.plugins.convention.kotlin.jvm)
  alias(libs.plugins.convention.kotlin.serialization)
}

dependencies {
  api(libs.serialization.json)
}
