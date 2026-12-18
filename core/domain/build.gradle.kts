// Use-cases and interfaces that several features share, such as reading the current session.
plugins {
    id("filmy.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(libs.kotlinx.coroutines.core)
            // IOException that works in common code.
            implementation(libs.kotlinx.io.core)
        }
    }
}
