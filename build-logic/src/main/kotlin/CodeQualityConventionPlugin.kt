import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.DetektPlugin
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintPlugin

class CodeQualityConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    target.pluginManager.apply(DetektPlugin::class.java)
    target.pluginManager.apply(KtlintPlugin::class.java)

    target.extensions.configure<DetektExtension> {
      buildUponDefaultConfig = true
      allRules = false
      parallel = true
      ignoreFailures = false
      config.setFrom(target.files(target.rootProject.file("detekt-config.yml")))
    }

    target.tasks.matching { it.name == "check" }.configureEach {
      dependsOn(target.tasks.withType<Detekt>())
      dependsOn("ktlintCheck")
    }
  }
}
