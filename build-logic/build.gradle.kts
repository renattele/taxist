plugins {
  `kotlin-dsl`
  `java-gradle-plugin`
}

dependencies {
  implementation(libs.android.gradle.plugin)
  implementation(libs.kotlin.gradle.plugin)
  implementation(libs.detekt.gradle.plugin)
  implementation(libs.ktlint.gradle.plugin)
}

  gradlePlugin {
    plugins {
    register("conventionAndroidApplication") {
      id = "convention.android-application"
      implementationClass = "AndroidApplicationConventionPlugin"
    }
    register("conventionAndroidLibrary") {
      id = "convention.android-library"
      implementationClass = "AndroidLibraryConventionPlugin"
    }
    register("conventionAndroidCompose") {
      id = "convention.android-compose"
      implementationClass = "AndroidComposeConventionPlugin"
    }
    register("conventionKotlinJvm") {
      id = "convention.kotlin-jvm"
      implementationClass = "KotlinJvmConventionPlugin"
    }
    register("conventionKotlinSerialization") {
      id = "convention.kotlin-serialization"
      implementationClass = "KotlinSerializationConventionPlugin"
    }
    register("conventionKotlinKsp") {
      id = "convention.kotlin-ksp"
      implementationClass = "KotlinKspConventionPlugin"
    }
    register("conventionCodeQuality") {
      id = "convention.code-quality"
      implementationClass = "CodeQualityConventionPlugin"
    }
  }
}
