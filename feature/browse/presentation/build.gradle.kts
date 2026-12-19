// Movies and shows by category, and discover with filters.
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
