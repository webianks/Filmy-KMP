// Shared components built on core:model, such as poster cards and paging states.
plugins {
    id("filmy.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            implementation(project(":core:designsystem"))
            implementation(libs.kotlinx.datetime)
            implementation(libs.jetbrains.compose.material3.adaptive)
            implementation(libs.androidx.paging.compose)
            implementation(libs.coil.compose)
            api(libs.kmpalette)
        }
    }
}
