plugins {
  alias(libs.plugins.convention.android.application)
  alias(libs.plugins.convention.kotlin.serialization)
  alias(libs.plugins.convention.android.compose)
  alias(libs.plugins.google.services)
  alias(libs.plugins.firebase.crashlytics)
  alias(libs.plugins.firebase.perf)
  alias(libs.plugins.firebase.appdistribution)
}

android {
  namespace = "ru.renattele.taxist.app"

  packaging {
    resources {
      excludes += "/META-INF/INDEX.LIST"
      excludes += "/META-INF/io.netty.versions.properties"
      excludes += "/META-INF/*.kotlin_module"
      excludes += "/META-INF/DEPENDENCIES"
      excludes += "/META-INF/LICENSE"
      excludes += "/META-INF/LICENSE.txt"
      excludes += "/META-INF/license.txt"
      excludes += "/META-INF/NOTICE"
      excludes += "/META-INF/NOTICE.txt"
      excludes += "/META-INF/notice.txt"
      excludes += "/META-INF/ASL2.0"
      excludes += "/META-INF/*.properties"
    }
  }

  buildTypes {
    debug {
      firebaseAppDistribution {
        artifactType = "APK"
        groups = "testers"
        serviceCredentialsFile = System.getenv("GOOGLE_APPLICATION_CREDENTIALS")
      }
    }
  }
}

dependencies {
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.foundation)
  implementation(libs.compose.material3)
  implementation(libs.compose.material.icons.extended)
  implementation(libs.compose.animation)
  implementation(libs.activity.compose)
  implementation(libs.navigation.compose)
  implementation(libs.compose.ui.tooling.preview)
  debugImplementation(libs.compose.ui.tooling)
  implementation(libs.androidx.core.ktx)
  implementation(libs.coroutines.android)
  implementation(libs.koin.android)
  implementation(libs.koin.compose)
  implementation(libs.ktor.client.core)
  implementation(libs.ktor.client.okhttp)
  implementation(libs.ktor.client.logging)
  implementation(libs.ktor.client.content.negotiation)
  implementation(libs.ktor.serialization.kotlinx.json)
  implementation(libs.serialization.json)
  implementation(libs.coil.compose)

  implementation(libs.decompose)
  implementation(libs.decompose.extensions.compose)

  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.analytics)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.perf)
  implementation(projects.core.analytics)

  implementation(projects.core.model)
  implementation(projects.core.domain)
  implementation(projects.core.data)
  implementation(projects.core.ui)
  implementation(projects.core.mcp)

  implementation(projects.feature.dashboard.api)
  implementation(projects.feature.dashboard.impl)
  implementation(projects.feature.providers.api)
  implementation(projects.feature.providers.impl)
  implementation(projects.feature.onboarding.api)
  implementation(projects.feature.onboarding.impl)
  implementation(projects.feature.settings.api)
  implementation(projects.feature.settings.impl)

  implementation(projects.feature.assist.impl)

  implementation(projects.core.ai)
  implementation(projects.core.common)
  testImplementation(libs.junit4)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
