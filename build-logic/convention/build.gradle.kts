plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    // compileOnly: the root build already loads these plugins (apply false), so modules
    // get them from there; here they are only needed to compile against their DSL.
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "filmy.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "filmy.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("featureDomain") {
            id = "filmy.feature.domain"
            implementationClass = "FeatureDomainConventionPlugin"
        }
        register("featureData") {
            id = "filmy.feature.data"
            implementationClass = "FeatureDataConventionPlugin"
        }
        register("featurePresentation") {
            id = "filmy.feature.presentation"
            implementationClass = "FeaturePresentationConventionPlugin"
        }
    }
}
