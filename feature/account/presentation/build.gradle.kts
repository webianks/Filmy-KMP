// Signing in and out, settings, onboarding, lists and the user's collections.
plugins {
    id("filmy.feature.presentation")
}

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
    }
}
