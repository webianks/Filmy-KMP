// Theme, icons and generic components. Knows nothing about movies.
plugins {
    id("filmy.kmp.compose")
}

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.components.resources)
        }
    }
}

// Public, so feature presentation modules can use the shared fonts and strings.
compose.resources {
    packageOfResClass = "com.webianks.filmy.core.designsystem.resources"
    publicResClass = true
}
