pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
  }
}

rootProject.name = "taxist"

includeBuild("build-logic")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(
  ":app",
  ":core:common",
  ":core:model",
  ":core:domain",
  ":core:data",
  ":core:database",
  ":core:datastore",
  ":core:network",
  ":core:designsystem",
  ":core:ui",
  ":core:ai",
  ":core:testing",
  ":core:mcp",
  ":core:analytics",
  ":feature:providers:api",
  ":feature:providers:impl",
  ":feature:assist:api",
  ":feature:assist:impl",
  ":feature:onboarding:api",
  ":feature:onboarding:impl",
  ":feature:dashboard:api",
  ":feature:dashboard:impl",
  ":feature:settings:api",
  ":feature:settings:impl",
)
