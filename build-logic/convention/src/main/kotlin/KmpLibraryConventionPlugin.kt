import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `filmy.kmp.library`: a Kotlin Multiplatform library for Android and iOS, set up like :shared.
 *
 * The Android namespace comes from the module's path: `:core:model` is
 * `com.webianks.filmy.core.model`, `:feature:search:data` is `com.webianks.filmy.feature.search.data`.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(21)

            val android = (this as ExtensionAware).extensions.getByName("android")
                as KotlinMultiplatformAndroidLibraryTarget
            android.apply {
                namespace = "com.webianks.filmy" + path.replace(':', '.')
                // Many modules share a name (every feature has a `data`), so name the Kotlin
                // module after the full path; otherwise their META-INF/<name>.kotlin_module
                // files would clash when the app is packaged.
                compilerOptions {
                    moduleName.set("filmy" + path.replace(':', '-'))
                }
                compileSdk = 37
                minSdk = 24
                // Runs commonTest on the JVM too, which is much faster than the iOS simulator.
                withHostTestBuilder {}
            }

            iosArm64()
            iosSimulatorArm64()

            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.library("kotlin-test"))
            }
        }
    }
}
