// Shared components built on core:model, such as poster cards and paging states.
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
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            implementation(project(":core:designsystem"))
            implementation(libs.kotlinx.datetime)
            implementation(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.material3.adaptive)
            implementation(libs.androidx.paging.compose)
            implementation(libs.coil.compose)
        }
    }
}

compose.resources {
    packageOfResClass = "com.webianks.filmy.core.ui.resources"
}
