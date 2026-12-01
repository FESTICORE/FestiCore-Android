package io.festicore.app.ads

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
import io.festicore.app.BuildConfig
import io.festicore.ui.designkit.component.ad.FestiCoreAdPlacement
import io.festicore.ui.designkit.component.ad.LocalFestiCoreAdPrivacyAction
import io.festicore.ui.designkit.component.ad.LocalFestiCoreAdSlot
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Composable
internal fun NativeAdHost(activity: Activity, content: @Composable () -> Unit) {
    val unit = remember {
        nativeAdUnit(
            BuildConfig.ADMOB_APP_ID,
            BuildConfig.ADMOB_NATIVE_UNIT,
            BuildConfig.ADMOB_ENABLED,
            BuildConfig.IS_STAGE,
            BuildConfig.DEBUG,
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
            val enabled = if (BuildConfig.IS_STAGE) FestiCoreAdPlacement.entries.toSet() else fetchNativeAdPlacements(BuildConfig.BASE_URL)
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
