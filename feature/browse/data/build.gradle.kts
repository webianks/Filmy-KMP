// Movies and shows by category, and discover with filters.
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
