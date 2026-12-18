// Repositories that several features share, such as session and account state, plus the TMDB
// response shapes (dtos) that more than one feature decodes and their mappers to core:model.
plugins {
    id("filmy.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            implementation(project(":core:model"))
            implementation(project(":core:network"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
            implementation(libs.koin.core)
            // api: the dtos are @Serializable, and feature data modules decode them too.
            api(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
            implementation(libs.ktor.client.mock)
        }
        iosTest.dependencies {
            implementation(libs.androidx.sqlite.bundled)
        }
    }
}
