pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Filmy"

include(":androidApp")
include(":shared")

// Core: one module per shared layer or concern.
include(":core:model")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":core:ui")
include(":core:navigation")

// Features: each split into domain, data and presentation.
include(":feature:browse:domain")
include(":feature:browse:data")
include(":feature:browse:presentation")
include(":feature:details:domain")
include(":feature:details:data")
include(":feature:details:presentation")
include(":feature:people:domain")
include(":feature:people:data")
include(":feature:people:presentation")
include(":feature:search:domain")
include(":feature:search:data")
include(":feature:search:presentation")
include(":feature:account:domain")
include(":feature:account:data")
include(":feature:account:presentation")
include(":feature:settings:domain")
include(":feature:settings:data")
include(":feature:settings:presentation")
