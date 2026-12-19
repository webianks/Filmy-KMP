// Popular people, a movie's or show's cast and crew, and a person's page.
plugins {
    id("filmy.feature.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.paging.compose)
            implementation(libs.kotlinx.datetime)
        }
        androidMain.dependencies {
            implementation(libs.androidx.palette.ktx)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
    }
}
