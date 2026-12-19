import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `filmy.kmp.compose`: adds Compose Multiplatform to a `filmy.kmp.library` module.
 *
 * Each module's `composeResources` get their own `Res`, in the namespace's `resources`
 * package: `:feature:details:presentation` has `com.webianks.filmy.feature.details.presentation.resources.Res`.
 */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("filmy.kmp.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply("org.jetbrains.compose")

        extensions.configure<KotlinMultiplatformExtension> {
            val android = (this as ExtensionAware).extensions.getByName("android")
                as KotlinMultiplatformAndroidLibraryTarget
            android.androidResources.enable = true

            sourceSets.getByName("commonMain").dependencies {
                implementation(libs.library("jetbrains-compose-runtime"))
                implementation(libs.library("jetbrains-compose-foundation"))
                implementation(libs.library("jetbrains-compose-ui"))
                implementation(libs.library("jetbrains-compose-material3"))
                implementation(libs.library("jetbrains-compose-ui-tooling-preview"))
                implementation(libs.library("jetbrains-compose-components-resources"))
            }
        }

        val compose = extensions.getByType(ComposeExtension::class.java)
        (compose as ExtensionAware).extensions.configure<ResourcesExtension>("resources") {
            packageOfResClass = "com.webianks.filmy" + path.replace(':', '.') + ".resources"
        }

        // Android Studio renders @Preview with ui-tooling, which the app itself never needs.
        dependencies.add("androidRuntimeClasspath", libs.library("jetbrains-compose-ui-tooling"))
    }
}
