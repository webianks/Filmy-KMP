import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.screenshot)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// API keys live in the gitignored secrets.properties at the repo root. Read through a
// provider so the configuration cache notices when the file changes.
val secrets = Properties().apply {
    load(
        StringReader(
            providers.fileContents(rootProject.layout.projectDirectory.file("secrets.properties"))
                .asText.get()
        )
    )
}

fun secretField(name: String) = "\"${secrets.getProperty(name)}\""

android {
    namespace = "tech.salroid.filmy"

    defaultConfig {
        applicationId = "tech.salroid.filmy"
        compileSdk = 37
        minSdk = 24
        targetSdk = 37
        versionCode = 25
        versionName = "4.0.0"
        multiDexEnabled = true
        resourceConfigurations += listOf("en", "de", "es-rES", "hi-rIN", "nl-rNL")
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
    }

    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "TMDB_API_KEY", secretField("TMDB_API_KEY"))
            buildConfigField("String", "TMDB_ACCESS_TOKEN", secretField("TMDB_ACCESS_TOKEN"))
            buildConfigField("String", "OMDB_API_KEY", secretField("OMDB_API_KEY"))
            // CI builds with a placeholder google-services.json, so it has
            // no Firebase project to upload the R8 mapping file to.
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = System.getenv("CI") == null
            }
        }

        create("releaseUnminified") {
            initWith(getByName("release"))
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }

        getByName("debug") {
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "TMDB_API_KEY", secretField("TMDB_API_KEY"))
            buildConfigField("String", "TMDB_ACCESS_TOKEN", secretField("TMDB_ACCESS_TOKEN"))
            buildConfigField("String", "OMDB_API_KEY", secretField("OMDB_API_KEY"))
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
    // Screens already moved, called from AppNavHost until navigation moves into shared.
    implementation(project(":core:model"))
    implementation(project(":core:datastore"))
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
    implementation(project(":feature:account:domain"))
    implementation(project(":feature:account:presentation"))
    implementation(project(":feature:browse:presentation"))
    implementation(project(":feature:details:presentation"))
    implementation(project(":feature:people:presentation"))
    implementation(project(":feature:search:presentation"))
    implementation(project(":feature:settings:presentation"))
    // androidContext() for initKoin's config.
    implementation(libs.koin.android)
    implementation(libs.koin.compose.viewmodel)

    implementation(libs.kotlin.stdlib.jdk7)
    implementation(libs.material)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.ktx)

    implementation(libs.androidx.paging.runtime.ktx)
    implementation(libs.androidx.paging.compose)

    implementation(libs.androidx.browser)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.palette.ktx)
    implementation(libs.androidx.concurrent.futures.ktx)

    implementation(libs.androidx.core.splashscreen)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.okhttp)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    "releaseUnminifiedImplementation"(libs.androidx.compose.ui.tooling)

    // Glance
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    testImplementation(libs.junit)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.core.ktx)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.mockk)
    testImplementation(libs.androidx.paging.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core.ktx)

    // Compose Preview Screenshot Testing
    "screenshotTestImplementation"(platform(libs.androidx.compose.bom))
    "screenshotTestImplementation"(libs.androidx.compose.ui.tooling)
    "screenshotTestImplementation"(libs.screenshot.validation.api)
}
