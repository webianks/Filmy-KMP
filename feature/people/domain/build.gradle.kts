// Popular people, a movie's or show's cast and crew, and a person's page.
plugins {
    id("filmy.feature.domain")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: the popular list is a Flow<PagingData>, and presentation caches it.
            api(libs.androidx.paging.common)
        }
    }
}
