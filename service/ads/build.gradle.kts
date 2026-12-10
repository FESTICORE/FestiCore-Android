import io.festicore.buildlogic.catalog
import io.festicore.buildlogic.lib

plugins {
    id("festicore.android.compose")
    id("festicore.kotlin.serialization")
}

// iOS Projects/Service/FestiCoreAds. AdMob · UMP SDK는 이 모듈에서만 쓴다.
dependencies {
    val libs = catalog
    implementation(project(":ui:designkit"))
    // 광고 배치 설정(api/v1/config/ads) 요청용 HttpClient 생성. 경계 규칙 예외
    implementation(project(":core:network:sources"))
    implementation(libs.lib("ktor-client-core"))
    implementation(libs.lib("kotlinx-coroutines-core"))
    implementation(libs.lib("lifecycle-runtime-compose"))
    implementation(libs.lib("google-mobile-ads"))
    implementation(libs.lib("google-ump"))

    testImplementation(libs.lib("junit"))
}
