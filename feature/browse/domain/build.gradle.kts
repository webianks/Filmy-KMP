// Movies and shows by category, and discover with filters.
plugins {
    id("filmy.feature.domain")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: the lists are Flow<PagingData>, and presentation caches them.
            api(libs.androidx.paging.common)
        }
    }
}
