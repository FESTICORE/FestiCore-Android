package io.festicore.ui.designkit.component.ad

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Optional app-owned content. Features and their previews remain independent of the ad SDK. */
enum class FestiCoreAdPlacement(val wireName: String) {
    FestivalList("festivalList"),
    LiveBoard("liveBoard"),
    FlagDirectory("flagDirectory"),
    FlagDetail("flagDetail"),
    Checklist("checklist"),
    Profile("profile"),
}

val LocalFestiCoreAdSlot = staticCompositionLocalOf<@Composable (FestiCoreAdPlacement) -> Unit> { {} }
val LocalFestiCoreAdPrivacyAction = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
fun FestiCoreAdSlot(placement: FestiCoreAdPlacement) = LocalFestiCoreAdSlot.current(placement)
