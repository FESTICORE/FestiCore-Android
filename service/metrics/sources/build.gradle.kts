import io.festicore.buildlogic.catalog
import io.festicore.buildlogic.lib

plugins {
    id("festicore.android.library")
    id("festicore.kotlin.serialization")
}

dependencies {
    val libs = catalog
    api(project(":service:metrics:interface"))
    implementation(project(":service:apiendpoint"))
    implementation(project(":service:device:interface"))
    implementation(project(":core:storage:interface"))
    implementation(project(":core:network:interface"))
    implementation(libs.lib("kotlinx-coroutines-core"))
    implementation(libs.lib("kotlinx-serialization-json"))

    implementation(platform(libs.lib("koin-bom")))
    implementation(libs.lib("koin-core"))

    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("kotlinx-coroutines-test"))
}
