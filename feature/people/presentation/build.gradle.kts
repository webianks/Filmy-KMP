// Popular people, a movie's or show's cast and crew, and a person's page.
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
