plugins {
  alias(libs.plugins.convention.android.library)
}

android {
  namespace = "ru.renattele.taxist.feature.assist.api"
}

dependencies {
  api(projects.core.model)
  api(projects.core.ui)
  api(libs.decompose)
}
