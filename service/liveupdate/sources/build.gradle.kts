import io.festicore.buildlogic.catalog
import io.festicore.buildlogic.lib

plugins {
    id("festicore.android.library")
}

dependencies {
    val libs = catalog
    api(project(":service:liveupdate:interface"))
    implementation(project(":domain:festival:interface"))
    implementation(project(":core:storage:interface"))
    implementation(project(":core:utility"))
    implementation(libs.lib("kotlinx-coroutines-core"))
    implementation(libs.lib("androidx-core"))
    implementation(libs.lib("work-runtime"))

    implementation(platform(libs.lib("koin-bom")))
    implementation(libs.lib("koin-android"))

    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("robolectric"))
    testImplementation(libs.lib("kotlinx-coroutines-test"))
}
