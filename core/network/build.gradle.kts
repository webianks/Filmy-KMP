// The one Ktor HttpClient, TMDB's config and auth, and the user's region and language on every
// request. No endpoints or DTOs: those are in core:data and the feature data modules, which
// get the HttpClient from Koin.
import com.codingfeline.buildkonfig.compiler.FieldSpec
import java.io.StringReader
import java.util.Properties

plugins {
    id("filmy.kmp.library")
    alias(libs.plugins.buildkonfig)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            // api: data modules make their calls with the HttpClient directly.
            api(libs.ktor.client.core)
            api(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test.kmp)
        }
    }
}

// TMDB's token from the gitignored secrets.properties at the repo root, as androidApp reads it.
val secrets = Properties().apply {
    load(
        StringReader(
            providers.fileContents(rootProject.layout.projectDirectory.file("secrets.properties"))
                .asText.get()
        )
    )
}

buildkonfig {
    packageName = "com.webianks.filmy.core.network"
    defaultConfigs {
        buildConfigField(FieldSpec.Type.STRING, "TMDB_ACCESS_TOKEN", secrets.getProperty("TMDB_ACCESS_TOKEN"))
    }
}
