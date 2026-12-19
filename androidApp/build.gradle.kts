import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.compose.screenshot)
}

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

    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":core:model"))
    implementation(project(":core:datastore"))
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))
    // androidContext() for initKoin's config.
    implementation(libs.koin.android)

    implementation(libs.kotlin.stdlib.jdk7)
    implementation(libs.material)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.ktx)

    implementation(libs.androidx.core.splashscreen)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    "releaseUnminifiedImplementation"(libs.androidx.compose.ui.tooling)

    // Glance
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    // Compose Preview Screenshot Testing
    "screenshotTestImplementation"(platform(libs.androidx.compose.bom))
    "screenshotTestImplementation"(libs.androidx.compose.ui.tooling)
    "screenshotTestImplementation"(libs.screenshot.validation.api)
    "screenshotTestImplementation"(project(":core:ui"))
    "screenshotTestImplementation"(project(":feature:account:presentation"))
    "screenshotTestImplementation"(project(":feature:browse:presentation"))
    "screenshotTestImplementation"(project(":feature:people:presentation"))
    "screenshotTestImplementation"(project(":feature:search:presentation"))
    "screenshotTestImplementation"(project(":feature:settings:presentation"))
}
