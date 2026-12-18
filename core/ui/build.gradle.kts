// Shared components built on core:model, such as poster cards and paging states.
plugins {
    id("filmy.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:designsystem"))
            implementation(libs.kotlinx.datetime)
        }
    }
}
