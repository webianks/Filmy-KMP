// Movies and shows by category, and discover with filters.
plugins {
    id("filmy.feature.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.paging.compose)
            implementation(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
    }
}
