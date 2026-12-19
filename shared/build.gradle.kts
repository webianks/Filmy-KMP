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
        namespace = "com.webianks.filmy.shared"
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
            // shared is the umbrella: it pulls in every module, so the iOS framework and
            // androidApp get them all through this one module. This is also where dependency
            // injection will connect each feature's data layer to its presentation layer.
            implementation(project(":core:model"))
            implementation(project(":core:network"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
            implementation(project(":core:domain"))
            implementation(project(":core:data"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:ui"))
            implementation(project(":core:navigation"))
            implementation(project(":feature:browse:domain"))
            implementation(project(":feature:browse:data"))
            implementation(project(":feature:browse:presentation"))
            implementation(project(":feature:details:domain"))
            implementation(project(":feature:details:data"))
            implementation(project(":feature:details:presentation"))
            implementation(project(":feature:people:domain"))
            implementation(project(":feature:people:data"))
            implementation(project(":feature:people:presentation"))
            implementation(project(":feature:search:domain"))
            implementation(project(":feature:search:data"))
            implementation(project(":feature:search:presentation"))
            implementation(project(":feature:account:domain"))
            implementation(project(":feature:account:data"))
            implementation(project(":feature:account:presentation"))
            implementation(project(":feature:settings:domain"))
            implementation(project(":feature:settings:data"))
            implementation(project(":feature:settings:presentation"))

            // api: startFilmyKoin takes Koin types, so its callers need them too.
            api(libs.koin.core)

            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.koin.compose.viewmodel)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.androidx.appcompat)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics)
        }
        iosMain.dependencies {
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.test.core.ktx)
            implementation(libs.junit)
            implementation(libs.robolectric)
        }
    }
}

// Generates the `Res` class for everything in src/commonMain/composeResources.
compose.resources {
    packageOfResClass = "com.webianks.filmy.shared.resources"
    publicResClass = false
}
