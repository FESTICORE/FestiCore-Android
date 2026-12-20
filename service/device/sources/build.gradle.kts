import io.festicore.buildlogic.catalog
import io.festicore.buildlogic.lib

plugins {
    id("festicore.android.library")
    id("festicore.kotlin.serialization")
}

dependencies {
    val libs = catalog
    api(project(":service:device:interface"))
    implementation(project(":core:storage:interface"))
    implementation(project(":service:apiendpoint"))
    implementation(project(":core:network:interface"))
    implementation(project(":core:logger"))
    implementation(project(":service:auth:interface"))
    implementation(project(":service:metrics:interface"))
    implementation(project(":domain:auth:interface"))
    implementation(libs.lib("kotlinx-coroutines-core"))
    implementation(libs.lib("androidx-core"))
    implementation(platform(libs.lib("firebase-bom")))
    implementation(libs.lib("firebase-messaging"))

    implementation(platform(libs.lib("koin-bom")))
    implementation(libs.lib("koin-core"))

    testImplementation(project(":core:network:sources"))
    testImplementation(libs.lib("ktor-client-mock"))
    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("kotlinx-coroutines-test"))
}
