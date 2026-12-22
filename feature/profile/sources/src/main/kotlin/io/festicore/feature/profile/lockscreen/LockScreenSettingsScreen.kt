package io.festicore.feature.profile.lockscreen

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.festicore.feature.profile.settings.SettingsSection
import io.festicore.service.analytics.event.AnalyticsScreen
import io.festicore.service.analytics.view.TrackScreen
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonSize
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.layout.fcScrollBottomInset
import io.festicore.ui.designkit.component.list.FCListRow
import io.festicore.ui.designkit.component.navigation.FCTopBar
import io.festicore.ui.designkit.component.navigation.FCTopBarStyle
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

/** 시스템 알림 · 승격 상태는 화면이 ON_RESUME마다 읽는다(알림 설정 화면과 같은 방식). */
@Composable
fun LockScreenSettingsScreen(
    viewModel: LockScreenSettingsViewModel,
    onBackRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TrackScreen(AnalyticsScreen.LockScreenSettings)
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    var settingsError by remember { mutableStateOf<String?>(null) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(viewModel, lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                settingsError = null
                viewModel.onSystemStatusChanged(readLockScreenSystemStatus(context))
            }
        }
        lifecycle.addObserver(observer)
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.onSystemStatusChanged(readLockScreenSystemStatus(context))
        }
        onDispose { lifecycle.removeObserver(observer) }
    }
    viewModel.collectSideEffect {
        when (it) {
            LockScreenSettingsSideEffect.BackRequested -> onBackRequested()

            LockScreenSettingsSideEffect.SystemSettingsRequested -> {
                if (!openLockScreenSystemSettings(context, state.system)) {
                    settingsError = "기기 설정을 열지 못했어요. 휴대전화 설정에서 앱 알림을 확인해 주세요."
                }
            }
        }
    }
    LockScreenSettingsContent(
        state = state,
        settingsError = settingsError,
        modifier = modifier,
        onBackTapped = viewModel::onBackTapped,
        onAutoStartToggled = viewModel::onAutoStartToggled,
        onTurnOffTapped = viewModel::onTurnOffTapped,
        onOpenSystemSettingsTapped = viewModel::onOpenSystemSettingsTapped,
    )
}

/** Figma S13-C: 상단바 · 그룹 제목 · 카드 · 각주 구조. iOS `Live Activity` 그룹을 Android 이름 `Live Update`로 둔다. */
@Composable
fun LockScreenSettingsContent(
    state: LockScreenSettingsState,
    modifier: Modifier = Modifier,
    settingsError: String? = null,
    onBackTapped: () -> Unit = {},
    onAutoStartToggled: (Boolean) -> Unit = {},
    onOpenSystemSettingsTapped: () -> Unit = {},
    onTurnOffTapped: () -> Unit = {},
) {
    Column(modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        FCTopBar(style = FCTopBarStyle.Back, title = "잠금화면", onBack = onBackTapped)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = FestiCoreSpacing.paddingP20, vertical = FestiCoreSpacing.paddingP20)
                .fcScrollBottomInset(),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
        ) {
            SettingsSection(
                title = "Live Update",
                footnote = "페스티벌 당일, 팩을 받은 페스티벌이면 잠금화면에 지금 무대가 자동으로 떠요. 내 일정을 넣으면 다음 일정까지 남은 시간도 함께 보여요.",
            ) {
                FCListRow(
                    label = "당일 자동 시작",
                    isOn = state.isAutoStartOn,
                    enabled = state.canTurnOn || state.isAutoStartOn,
                    onIsOnChange = onAutoStartToggled,
                )
            }
            val shown = state.shownFestivalName
            SettingsSection(
                title = "지금 잠금화면",
                footnote =
                    if (shown != null) {
                        "끄면 오늘은 다시 뜨지 않아요. 라이브 보드에서 다시 켤 수 있어요."
                    } else {
                        "당일인데도 뜨지 않으면 휴대전화 설정에서 FESTICORE 알림이 켜져 있는지 확인해 주세요."
                    },
            ) {
                if (shown != null) {
                    FCListRow(label = shown.ifEmpty { "표시 중인 페스티벌" }, value = "표시 중", onClick = {})
                    FCListRow(label = "잠금화면에서 끄기", isDestructive = true, onClick = onTurnOffTapped)
                } else {
                    FCListRow(label = "표시 중인 페스티벌", value = "없음", onClick = {})
                }
                FCListRow(label = "시스템 설정 열기", onClick = onOpenSystemSettingsTapped)
            }
            // 알림 · 승격이 막혀 있으면 이유를 알린다.
            state.system?.takeIf { !it.notificationsEnabled || it.promotion == LiveUpdatePromotion.Blocked }?.let { system ->
                Text(
                    text = lockScreenStatusText(system),
                    style = FestiCoreTextStyle.baseFootnoteRegular.textStyle,
                    color = FestiCoreSemanticColor.labelNeutral.color,
                )
            }
            settingsError?.let {
                Text(
                    text = it,
                    style = FestiCoreTextStyle.baseFootnoteRegular.textStyle,
                    color = FestiCoreSemanticColor.labelAssistive.color,
                )
            }
        }
    }
}

internal fun lockScreenStatusText(system: LockScreenSystemStatus): String = when {
    !system.notificationsEnabled -> "기기 알림이 꺼져 있어 잠금화면에 표시할 수 없어요. 시스템 설정에서 알림을 허용해 주세요."
    system.promotion == LiveUpdatePromotion.Allowed -> "잠금화면 위쪽과 상태 표시줄에 실시간으로 표시돼요."
    system.promotion == LiveUpdatePromotion.Blocked -> "지금은 일반 알림으로 표시돼요. 시스템 설정에서 실시간 정보 표시를 허용해 주세요."
    else -> "이 기기에서는 일반 알림으로 표시돼요."
}

private fun readLockScreenSystemStatus(context: Context): LockScreenSystemStatus {
    val manager = context.getSystemService(NotificationManager::class.java)
    val enabled = manager?.areNotificationsEnabled() == true
    val promotion = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA -> LiveUpdatePromotion.Unsupported
        manager?.canPostPromotedNotifications() == true -> LiveUpdatePromotion.Allowed
        else -> LiveUpdatePromotion.Blocked
    }
    return LockScreenSystemStatus(enabled, promotion)
}

/** 승격 설정 화면이 없는 기기가 있어 앱 알림 설정 → 앱 정보 순으로 물러선다. 모두 실패하면 false. */
private fun openLockScreenSystemSettings(context: Context, system: LockScreenSystemStatus?): Boolean {
    val packageName = context.packageName
    val candidates = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && system?.notificationsEnabled == true) {
            add(Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        }
        add(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        add(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
    }
    return candidates.any { intent -> runCatching { context.startActivity(intent) }.isSuccess }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun LockScreenSettingsPreview() {
    LockScreenSettingsContent(
        state = LockScreenSettingsState(
            isAutoStartOn = true,
            system = LockScreenSystemStatus(notificationsEnabled = true, promotion = LiveUpdatePromotion.Allowed),
        ),
    )
}
