// Preferences: session id, language, settings.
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
