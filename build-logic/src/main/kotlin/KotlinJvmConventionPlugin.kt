import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.gradle.api.tasks.compile.JavaCompile
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

class KotlinJvmConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    target.pluginManager.apply("org.jetbrains.kotlin.jvm")
    target.tasks.withType(KotlinCompile::class.java).configureEach {
      compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
      }
    }
    target.tasks.withType(JavaCompile::class.java).configureEach {
      sourceCompatibility = "17"
      targetCompatibility = "17"
    }
  }
}
