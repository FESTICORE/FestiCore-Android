package io.festicore.service.ads

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import io.festicore.ui.designkit.component.ad.FestiCoreAdPlacement
import io.festicore.ui.designkit.component.ad.LocalFestiCoreAdPrivacyAction
import io.festicore.ui.designkit.component.ad.LocalFestiCoreAdSlot
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * 광고 환경 값. app이 flavor 빌드 설정(`BuildConfig`)에서 채워 넘긴다(iOS `FestiCoreAds` xcconfig 값).
 * [stage]는 모든 배치를 켜고 Google 샘플 단위만 쓴다. 운영은 [baseUrl] `api/v1/config/ads`가 켠 배치만 그린다.
 */
data class NativeAdEnvironment(
    val appId: String,
    val nativeUnit: String,
    val enabled: Boolean,
    val stage: Boolean,
    val debug: Boolean,
    val baseUrl: String,
)

/**
 * 앱 화면 전체를 감싸 UMP 동의 뒤 네이티브 광고 자리를 채운다(iOS `FestiCoreAdsRoot`).
 * 광고를 쓸 수 없거나 받지 못한 배치는 영역을 그리지 않는다.
 */
@Composable
fun NativeAdHost(
    activity: Activity,
    environment: NativeAdEnvironment,
    content: @Composable () -> Unit,
) {
    val unit = remember(environment) {
        nativeAdUnit(
            environment.appId,
            environment.nativeUnit,
            environment.enabled,
            environment.stage,
            environment.debug,
        )
    }
    if (unit == null) {
        content()
        return
    }

    var placements by remember { mutableStateOf(emptySet<FestiCoreAdPlacement>()) }
    var foregroundVisit by remember { mutableStateOf(0) }
    var canRequest by remember { mutableStateOf(false) }
    var needsPrivacyOptions by remember { mutableStateOf(false) }
    var showingPrivacyOptions by remember { mutableStateOf(false) }
    var sdkReady by remember { mutableStateOf(false) }
    val consent = remember(activity) { UserMessagingPlatform.getConsentInformation(activity.applicationContext) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) foregroundVisit++
            if (event == Lifecycle.Event.ON_STOP) placements = emptySet()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(foregroundVisit) {
        if (foregroundVisit > 0) {
            val enabled = if (environment.stage) FestiCoreAdPlacement.entries.toSet() else fetchNativeAdPlacements(environment.baseUrl)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) placements = enabled
        }
    }
    val hasPlacement = placements.isNotEmpty()
    DisposableEffect(activity, hasPlacement) {
        var active = true
        canRequest = false
        if (hasPlacement) {
            consent.requestConsentInfoUpdate(
                activity,
                ConsentRequestParameters.Builder().build(),
                {
                    if (active) {
                        needsPrivacyOptions = consent.needsPrivacyOptions()
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                            if (active) {
                                needsPrivacyOptions = consent.needsPrivacyOptions()
                                canRequest = error == null && consent.canRequestAds()
                            }
                        }
                    }
                },
                { if (active) needsPrivacyOptions = consent.needsPrivacyOptions() },
            )
        }
        onDispose { active = false }
    }
    LaunchedEffect(canRequest) {
        if (canRequest && !sdkReady) {
            withContext(Dispatchers.IO) {
                suspendCancellableCoroutine { continuation ->
                    MobileAds.initialize(activity.applicationContext) {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                }
            }
            sdkReady = true
        }
    }
    val privacyAction: (() -> Unit)? = if (needsPrivacyOptions && !showingPrivacyOptions) {
        {
            showingPrivacyOptions = true
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
                showingPrivacyOptions = false
                needsPrivacyOptions = consent.needsPrivacyOptions()
                canRequest = error == null && hasPlacement && consent.canRequestAds()
            }
        }
    } else {
        null
    }
    CompositionLocalProvider(
        LocalFestiCoreAdPrivacyAction provides privacyAction,
        LocalFestiCoreAdSlot provides { placement ->
            if (sdkReady && canRequest && !showingPrivacyOptions && placement in placements) {
                NativeAdSlot(activity, unit)
            }
        },
        content = content,
    )
}

private fun ConsentInformation.needsPrivacyOptions(): Boolean =
    privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

@Composable
private fun NativeAdSlot(activity: Activity, adUnit: String) {
    var ad by remember(activity, adUnit) { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(activity, adUnit) {
        var active = true
        val loader = AdLoader.Builder(activity, adUnit).forNativeAd { received ->
            if (active) {
                ad?.destroy()
                ad = received
            } else {
                received.destroy()
            }
        }.withNativeAdOptions(
            NativeAdOptions.Builder().setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT).build(),
        ).build()
        loader.loadAd(AdRequest.Builder().build())
        onDispose {
            active = false
            ad?.destroy()
            ad = null
        }
    }
    ad?.let { FestiCoreNativeAdCard(it) }
}
