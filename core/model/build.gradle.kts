// Plain data classes every layer shares: Movie, TvShow, Person, Profile.
plugins {
    id("filmy.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: every type here is @Serializable, so consumers decode them with this too.
            api(libs.kotlinx.serialization.json)
        }
    }
}
