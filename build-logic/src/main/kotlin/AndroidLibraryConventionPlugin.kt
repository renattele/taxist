import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class AndroidLibraryConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    target.pluginManager.apply("com.android.library")
    target.pluginManager.apply("org.jetbrains.kotlin.android")

    val libs = target.extensions.getByType<org.gradle.api.artifacts.VersionCatalogsExtension>()
      .named("libs")

    val ext = target.extensions.getByType(LibraryExtension::class.java)
    ext.compileSdk = libs.findVersion("compile-sdk").get().toString().toInt()
    ext.defaultConfig.apply {
      minSdk = libs.findVersion("min-sdk").get().toString().toInt()
      testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    ext.buildFeatures.apply {
      buildConfig = true
    }
    ext.packaging.resources.excludes.addAll(setOf("META-INF/AL2.0", "META-INF/LGPL2.1"))

    val javaVersion = JavaVersion.toVersion(libs.findVersion("java-version").get().toString())
    ext.compileOptions.sourceCompatibility = javaVersion
    ext.compileOptions.targetCompatibility = javaVersion

    target.tasks.withType(KotlinCompile::class.java).configureEach {
      compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(javaVersion.toString()))
      }
    }
  }
}
