plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "model-generator"

// Convention plugins
includeBuild("build-logic")

include(":model")
include(":generator")
include(":cli")
