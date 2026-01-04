plugins {
  alias(libs.plugins.convention.kotlin.jvm)
}

dependencies {
  api(libs.junit4)
  api(libs.coroutines.test)
  api(libs.mockk)
  api(libs.turbine)
  api(libs.koin.core)
}
