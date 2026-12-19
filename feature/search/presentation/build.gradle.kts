// Search across movies, TV shows and people.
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
