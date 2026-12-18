// The shared module: code that runs on both Android and iOS.
//
//   src/commonMain   Kotlin + Compose Multiplatform code for both platforms
//   src/androidMain  Android-only `actual`s; can use any Android/androidx API
//   src/iosMain      iOS-only `actual`s; can call Apple frameworks (platform.UIKit, platform.Foundation, ...)
//   src/commonTest   tests that run on the JVM (testAndroidHostTest) and the iOS simulator
//
// androidApp depends on this module like on any Android library. iosApp links the
// `Shared` framework that this module builds (see iosApp's "Compile Kotlin Framework" phase).
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(21)

    // Target 1: Android, built as an Android library (AGP 9's KMP library plugin).
    android {
        namespace = "tech.salroid.filmy.shared"
        compileSdk = 37
        minSdk = 24

        // Compose Multiplatform resources need Android resource processing turned on.
        androidResources {
            enable = true
        }

        // Runs commonTest on the JVM too, which is much faster than the iOS simulator.
        withHostTestBuilder {}
    }

    // Target 2: iOS. Real devices (arm64) and the simulator on Apple silicon.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Generates the `Res` class for everything in src/commonMain/composeResources.
compose.resources {
    packageOfResClass = "tech.salroid.filmy.shared.resources"
    publicResClass = false
}
