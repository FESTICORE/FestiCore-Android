import io.festicore.buildlogic.AndroidConfig
import io.festicore.buildlogic.catalog
import io.festicore.buildlogic.lib
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("com.android.application")
    id("io.sentry.android.gradle")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

fun environmentConfig(name: String): Properties = Properties().also {
    it.load(providers.fileContents(layout.projectDirectory.file("config/$name.properties")).asText.get().reader())
}

// 비밀 값은 추적하지 않는 local.properties 또는 CI 환경 변수에서 읽는다. 없으면 빈 문자열.
val localProperties = Properties().also { properties ->
    providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull?.let { properties.load(it.reader()) }
}

fun secretValue(key: String): String = providers.environmentVariable(key).orNull ?: localProperties.getProperty(key).orEmpty()

fun buildConfigString(value: String): String = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "io.festicore.app"
    compileSdk = AndroidConfig.COMPILE_SDK
    ndkVersion = AndroidConfig.NDK_VERSION

    defaultConfig {
        // Play Console 앱(io.festiCore.co)의 패키지 이름. 대소문자까지 같아야 업로드된다. stage는 config의 접미사(.stage)를 붙인다
        applicationId = AndroidConfig.APPLICATION_ID
        minSdk = AndroidConfig.MIN_SDK
        targetSdk = AndroidConfig.TARGET_SDK
        // 빌드 번호는 배포 때 -Pfesticore.versionCode=N으로 넣는다. 로컬 기본값 1
        versionCode = providers.gradleProperty("festicore.versionCode").map(String::toInt).getOrElse(1)
        versionName = AndroidConfig.VERSION_NAME
        // Mixpanel 토큰(FESTICORE_MIXPANEL_TOKEN, iOS xcconfig와 같은 이름). 비면 service/analytics가 Mixpanel을 시작하지 않는다.
        buildConfigField("String", "MIXPANEL_TOKEN", buildConfigString(secretValue("FESTICORE_MIXPANEL_TOKEN")))
        buildConfigField("String", "SENTRY_DSN", buildConfigString(secretValue("FESTICORE_SENTRY_DSN")))
        // Google Routes API 키(FESTICORE_GOOGLE_ROUTES_API_KEY). 비면 귀가 카드는 도보만 직선거리로 어림한다(설계 R6 쟁점 F4).
        buildConfigField("String", "GOOGLE_ROUTES_API_KEY", buildConfigString(secretValue("FESTICORE_GOOGLE_ROUTES_API_KEY")))
    }

    flavorDimensions += "environment"
    productFlavors {
        listOf("stage", "prod").forEach { name ->
            create(name) {
                val config = environmentConfig(name)
                dimension = "environment"
                resValue("string", "app_name", config.getProperty("APP_NAME"))
                buildConfigField("Boolean", "IS_STAGE", (name == "stage").toString())
                applicationIdSuffix = config.getProperty("APPLICATION_ID_SUFFIX").orEmpty().ifEmpty { null }
                // AdMob ID는 공개 값이라 config/{flavor}.properties(ADMOB_APP_ID · ADMOB_NATIVE_UNIT · ADMOB_ENABLED)에 둔다(iOS xcconfig).
                // 같은 이름의 비밀(FESTICORE_ADMOB_ANDROID_*)이 있으면 그 값을 쓴다. stage는 항상 Google 샘플 앱 ID다.
                fun admobValue(secretKey: String, configKey: String): String =
                    secretValue(secretKey).trim().ifEmpty { config.getProperty(configKey).orEmpty().trim() }
                val admobAppId = if (name == "stage") {
                    "ca-app-pub-3940256099942544~3347511713"
                } else {
                    admobValue("FESTICORE_ADMOB_ANDROID_APP_ID", "ADMOB_APP_ID")
                }
                val validAdMobAppId = Regex("ca-app-pub-[0-9]{16}~[0-9]{10}").matches(admobAppId)
                val admobOptInKey = if (name == "stage") "FESTICORE_ADMOB_ANDROID_STAGE_TEST" else "FESTICORE_ADMOB_ANDROID_ENABLED"
                manifestPlaceholders["admobAppId"] = if (validAdMobAppId) admobAppId else "ca-app-pub-3940256099942544~3347511713"
                buildConfigField("String", "ADMOB_APP_ID", buildConfigString(admobAppId))
                buildConfigField(
                    "String",
                    "ADMOB_NATIVE_UNIT",
                    buildConfigString(admobValue("FESTICORE_ADMOB_ANDROID_NATIVE_UNIT", "ADMOB_NATIVE_UNIT")),
                )
                buildConfigField("Boolean", "ADMOB_ENABLED", (admobValue(admobOptInKey, "ADMOB_ENABLED") == "true").toString())
                buildConfigField("String", "BASE_URL", "\"${config.getProperty("BASE_URL").orEmpty()}\"")
                // 공개 값(웹 OAuth 클라이언트 ID · 약관 주소). 비밀 값은 여기에 두지 않는다.
                buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", "\"${config.getProperty("GOOGLE_SERVER_CLIENT_ID").orEmpty()}\"")
                buildConfigField("String", "LEGAL_BASE_URL", "\"${config.getProperty("LEGAL_BASE_URL").orEmpty()}\"")
                // Firebase 값(FESTICORE_FIREBASE_{STAGE,PROD}_*). 비면 service/config가 Firebase를 초기화하지 않는다.
                listOf("API_KEY", "APP_ID", "PROJECT_ID", "SENDER_ID").forEach { field ->
                    val value = secretValue("FESTICORE_FIREBASE_${name.uppercase()}_$field")
                    buildConfigField("String", "FIREBASE_$field", buildConfigString(value))
                }
                // Analytics는 기본 앱의 google_app_id 리소스를 읽는다. 완전한 기존 설정만 생성한다.
                val firebaseResources = mapOf(
                    "API_KEY" to "google_api_key",
                    "APP_ID" to "google_app_id",
                    "PROJECT_ID" to "project_id",
                    "SENDER_ID" to "gcm_defaultSenderId",
                )
                val firebaseValues = firebaseResources.mapValues { (field, _) ->
                    secretValue("FESTICORE_FIREBASE_${name.uppercase()}_$field").trim()
                }
                if (firebaseValues.values.all { it.isNotEmpty() }) {
                    firebaseResources.forEach { (field, resource) -> resValue("string", resource, firebaseValues.getValue(field)) }
                }
            }
        }
    }

    // Play 업로드 키(FESTICORE_UPLOAD_*). 값이 모두 있을 때만 release를 서명한다. 없으면 서명 안 된 AAB가 나온다.
    val uploadStoreFile = secretValue("FESTICORE_UPLOAD_STORE_FILE").trim()
    val uploadSigning = listOf("FESTICORE_UPLOAD_STORE_PASSWORD", "FESTICORE_UPLOAD_KEY_ALIAS", "FESTICORE_UPLOAD_KEY_PASSWORD")
        .all { secretValue(it).isNotEmpty() } && uploadStoreFile.isNotEmpty() && file(uploadStoreFile).isFile
    if (uploadSigning) {
        signingConfigs.create("upload") {
            storeFile = file(uploadStoreFile)
            storePassword = secretValue("FESTICORE_UPLOAD_STORE_PASSWORD")
            keyAlias = secretValue("FESTICORE_UPLOAD_KEY_ALIAS")
            keyPassword = secretValue("FESTICORE_UPLOAD_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            if (uploadSigning) signingConfig = signingConfigs.getByName("upload")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Play가 네이티브 비정상 종료를 풀 수 있게 기호를 AAB에 넣는다.
            ndk.debugSymbolLevel = "SYMBOL_TABLE"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

sentry {
    ignoredBuildTypes.set(setOf("debug"))
    ignoredFlavors.set(setOf("stage"))

    // 배포 AAB에 R8 매핑 UUID를 넣는다. 업로드는 릴리스 인증을 연결할 때 별도로 켠다.
    includeProguardMapping.set(true)
    autoUploadProguardMapping.set(false)

    autoInstallation.enabled.set(false)
    tracingInstrumentation.enabled.set(false)
    runtimeOptimizations.enabled.set(false)
    includeDependenciesReport.set(false)
    includeSourceContext.set(false)
    uploadNativeSymbols.set(false)
    telemetry.set(false)
}

extensions.configure<KotlinAndroidProjectExtension> {
    jvmToolchain(AndroidConfig.JVM_TOOLCHAIN)
}

dependencies {
    val libs = catalog
    implementation(platform(libs.lib("compose-bom")))
    implementation(libs.lib("compose-ui"))
    implementation(libs.lib("compose-material3"))
    implementation(libs.lib("compose-ui-tooling-preview"))
    debugImplementation(libs.lib("compose-ui-tooling"))
    implementation(libs.lib("activity-compose"))

    implementation(platform(libs.lib("koin-bom")))
    implementation(libs.lib("koin-android"))
    implementation(libs.lib("koin-compose-viewmodel"))

    implementation(libs.lib("orbit-core"))
    implementation(libs.lib("orbit-viewmodel"))
    implementation(libs.lib("orbit-compose"))

    implementation(libs.lib("navigation3-runtime"))
    implementation(libs.lib("navigation3-ui"))
    implementation(libs.lib("lifecycle-viewmodel-navigation3"))
    implementation(libs.lib("kotlinx-serialization-json"))

    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("orbit-test"))
    testImplementation(libs.lib("kotlinx-coroutines-test"))
}
