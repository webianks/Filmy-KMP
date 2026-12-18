import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** `filmy.kmp.compose`: adds Compose Multiplatform to a `filmy.kmp.library` module. */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("filmy.kmp.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply("org.jetbrains.compose")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                implementation(libs.library("jetbrains-compose-runtime"))
                implementation(libs.library("jetbrains-compose-foundation"))
                implementation(libs.library("jetbrains-compose-ui"))
                implementation(libs.library("jetbrains-compose-material3"))
                implementation(libs.library("jetbrains-compose-ui-tooling-preview"))
            }
        }

        // Android Studio renders @Preview with ui-tooling, which the app itself never needs.
        dependencies.add("androidRuntimeClasspath", libs.library("jetbrains-compose-ui-tooling"))
    }
}
