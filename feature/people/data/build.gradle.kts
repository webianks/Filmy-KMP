// Popular people, a movie's or show's cast and crew, and a person's page.
plugins {
    id("filmy.feature.data")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
            implementation(libs.ktor.client.mock)
            implementation(libs.androidx.paging.testing)
        }
    }
}
