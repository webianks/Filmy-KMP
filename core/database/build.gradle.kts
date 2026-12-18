// The one Room database: its DAOs, entities and migrations.
plugins {
    id("filmy.kmp.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            api(libs.androidx.room.runtime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.androidx.sqlite.bundled)
        }
        iosTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.sqlite.framework)
            implementation(libs.androidx.test.core.ktx)
            implementation(libs.junit)
            implementation(libs.kotlinx.coroutines.test.kmp)
            implementation(libs.robolectric)
        }
    }
}

// KSP runs per target: one missing here leaves FilmyDatabaseConstructor unresolved there.
dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}

room {
    schemaDirectory("$projectDir/schemas")
}
