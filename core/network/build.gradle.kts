// The HTTP client, TMDB config and auth headers.
plugins {
    id("filmy.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
        }
    }
}
