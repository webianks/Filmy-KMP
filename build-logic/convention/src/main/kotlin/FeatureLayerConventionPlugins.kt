import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/*
 * The three layers of a feature, each its own module:
 *
 *   :feature:<name>:domain        models, repository interfaces, use-cases (only where there is real logic)
 *   :feature:<name>:data          implements the domain's repository interfaces: API calls, DAOs
 *   :feature:<name>:presentation  screens, components, ViewModels
 *
 * data and presentation both depend on the feature's own domain, never on each other, and
 * no feature depends on another feature. :shared depends on all of them and wires data to
 * presentation through dependency injection.
 */

/** `filmy.feature.domain`: plain Kotlin, no Compose and no data sources. */
class FeatureDomainConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("filmy.kmp.library")
        commonMainDependencies {
            api(project(":core:model"))
            // api: presentation reaches core:domain (crash reporting, shared interfaces)
            // through its feature's domain, never through data.
            api(project(":core:domain"))
        }
    }
}

/** `filmy.feature.data`: the feature's domain, plus core's network, database and storage. */
class FeatureDataConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("filmy.kmp.library")
        commonMainDependencies {
            implementation(project(siblingPath("domain")))
            implementation(project(":core:model"))
            implementation(project(":core:data"))
            implementation(project(":core:network"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
        }
    }
}

/** `filmy.feature.presentation`: Compose, the feature's domain, and core's UI modules. */
class FeaturePresentationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("filmy.kmp.compose")
        commonMainDependencies {
            implementation(project(siblingPath("domain")))
            implementation(project(":core:model"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:ui"))
            implementation(project(":core:navigation"))
            implementation(libs.library("jetbrains-lifecycle-viewmodel"))
            implementation(libs.library("koin-core-viewmodel"))
            implementation(libs.library("koin-compose-viewmodel"))
            implementation(libs.library("jetbrains-lifecycle-runtime-compose"))
            implementation(libs.library("coil-compose"))
        }
    }
}

/** `:feature:search:data` → `:feature:search:domain`. */
private fun Project.siblingPath(name: String): String =
    "${requireNotNull(parent) { "$path must be inside a feature" }.path}:$name"

private fun Project.commonMainDependencies(
    block: org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler.() -> Unit,
) = extensions.configure<KotlinMultiplatformExtension> {
    sourceSets.getByName("commonMain").dependencies(block)
}
