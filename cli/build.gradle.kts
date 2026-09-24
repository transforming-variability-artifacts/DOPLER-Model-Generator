plugins {
    id("dopler.kotlin-conventions")
    id("dopler.kotlin-serialization")
    id("dopler.shadow")
    application
}

dependencies {
    implementation(project(":generator"))
    implementation(project(":model"))
    implementation(libs.picocli)
    implementation(libs.kotlinx.serialization.json)
}

application {
    mainClass = "io.github.cantreproduce.dopler.cli.MainKt"
}

tasks.shadowJar {
    archiveBaseName = "dopler-cli"
    archiveClassifier = ""
    archiveVersion = ""
}
