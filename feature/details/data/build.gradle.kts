// Movie and show details, plus seasons, reviews, the gallery and franchises.
import com.codingfeline.buildkonfig.compiler.FieldSpec
import java.io.StringReader
import java.util.Properties

plugins {
    id("filmy.feature.data")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test.kmp)
            implementation(libs.ktor.client.mock)
        }
    }
}

// OMDb's key from the gitignored secrets.properties at the repo root. Only the ratings use it.
val secrets = Properties().apply {
    load(
        StringReader(
            providers.fileContents(rootProject.layout.projectDirectory.file("secrets.properties"))
                .asText.get()
        )
    )
}

buildkonfig {
    packageName = "com.webianks.filmy.feature.details.data"
    defaultConfigs {
        buildConfigField(FieldSpec.Type.STRING, "OMDB_API_KEY", secrets.getProperty("OMDB_API_KEY"))
    }
}
