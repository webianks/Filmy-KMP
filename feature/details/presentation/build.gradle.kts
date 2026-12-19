// Movie and show details, plus seasons, reviews, the gallery and franchises.
plugins {
    id("filmy.feature.presentation")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.browser)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
    }
}
