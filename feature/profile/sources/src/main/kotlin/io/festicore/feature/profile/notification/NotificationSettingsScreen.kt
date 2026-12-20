package io.festicore.feature.profile.notification
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.festicore.domain.festival.notificationsettings.NotificationSetting
import io.festicore.feature.profile.settings.SettingsRowDivider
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
import io.festicore.ui.designkit.component.overlay.FCBanner
import io.festicore.ui.designkit.component.skeleton.FCSkeletonShape
import io.festicore.ui.designkit.component.skeleton.FCSkeletonView
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun NotificationSettingsScreen(viewModel: NotificationSettingsViewModel, onBack: () -> Unit) {
    TrackScreen(AnalyticsScreen.NotificationSettings)
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(true) }
    var settingsError by remember { mutableStateOf<String?>(null) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // 매니페스트 권한은 실행 중 바뀌지 않으므로 한 번만 읽는다.
    val systemSettingsAvailable =
        remember(context) {
            android.os.Build.VERSION.SDK_INT < 33 || run {
                @Suppress("DEPRECATION")
                val permissions = context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.GET_PERMISSIONS,
                ).requestedPermissions
                permissions?.contains(android.Manifest.permission.POST_NOTIFICATIONS) == true
            }
        }
    DisposableEffect(viewModel, lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                enabled = context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
                // 설정에서 돌아오면 지난 '열지 못했어요' 문구는 지운다.
                if (enabled) settingsError = null
                viewModel.onResume()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    NotificationSettingsContent(
        state = state.copy(error = settingsError ?: state.error),
        notificationsEnabled = enabled,
        systemSettingsAvailable = systemSettingsAvailable,
        onBack = {
            viewModel.onBackTapped()
            onBack()
        },
        onRetry = viewModel::onRetryTapped,
        onToggle = { key, value -> viewModel.onToggle(key, value) },
        onOpenSystemSettings = {
            viewModel.onOpenSystemSettingsTapped()
            settingsError = null
            val opened = runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }.recoverCatching {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
            }
            if (opened.isFailure) settingsError = "기기 설정을 열지 못했어요. 휴대전화 설정에서 앱 알림을 확인해 주세요."
        },
    )
}

@Composable
fun NotificationSettingsContent(
    state: NotificationSettingsState,
    notificationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    systemSettingsAvailable: Boolean = true,
    onBack: () -> Unit = {},
    onOpenSystemSettings: () -> Unit = {},
    onRetry: () -> Unit = {},
    onToggle: (NotificationSetting, Boolean) -> Unit = { _, _ -> },
) {
    // iOS `isDeviceNotificationOff`: 기기 알림이 꺼져 있으면 행을 비활성화하고 꺼진 채로 보인다.
    val deviceOff = !notificationsEnabled && systemSettingsAvailable
    Column(modifier.fillMaxSize().background(FestiCoreSemanticColor.backgroundNormal.color)) {
        FCTopBar(style = FCTopBarStyle.Back, title = "알림", onBack = onBack)
        if (state.terminal || state.values.isEmpty()) {
            if (state.error == null && !state.terminal) {
                NotificationLoading()
            } else {
                NotificationLoadFailure(
                    detail = state.error.takeIf { state.terminal },
                    showsRetry = !state.terminal && !state.loading,
                    onRetry = onRetry,
                )
            }
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = FestiCoreSpacing.paddingP16)
                    .padding(top = FestiCoreSpacing.paddingP16).fcScrollBottomInset(),
                verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
            ) {
                if (deviceOff) {
                    FCBanner("기기 설정에서 알림이 꺼져 있어요 · 설정 열기", onClick = onOpenSystemSettings)
                }
                NotificationGroup(
                    "깃발 · 크루",
                    listOf(
                        "팔로우한 깃발 이동" to NotificationSetting.FlagStatus,
                        "크루원 상태" to NotificationSetting.CrewStatus,
                        "크루 모여! 요청" to NotificationSetting.CrewGather,
                    ),
                    "크루원 상태는 소리 없이 와요. 모여! 요청만 소리로 알려 드려요.",
                    state.values,
                    deviceOff,
                    onToggle,
                )
                NotificationGroup(
                    "공연 · 귀가",
                    listOf(
                        "공연 10분 전" to NotificationSetting.SetReminders,
                        "귀가 알림" to NotificationSetting.Homecoming,
                    ),
                    "귀가 알림은 공연이 끝나기 1시간 전에 막차와 셔틀 시간을 알려 드려요.",
                    state.values,
                    deviceOff,
                    onToggle,
                )
                NotificationGroup(
                    "팩",
                    listOf("팩 업데이트" to NotificationSetting.PackUpdates),
                    "시간표가 바뀌면 받은 팩을 새로 받으라고 알려 드려요.",
                    state.values,
                    deviceOff,
                    onToggle,
                )
                if (NotificationSetting.OfficialNews in state.values) {
                    NotificationGroup(
                        "축제 소식",
                        listOf("공식 인스타그램 새 게시물" to NotificationSetting.OfficialNews),
                        "고정한 축제의 공식 인스타그램에 새 게시물이 올라오면 알려 드려요.",
                        state.values,
                        deviceOff,
                        onToggle,
                    )
                }
                state.error?.let { message ->
                    Text(
                        message,
                        style = FestiCoreTextStyle.baseFootnoteRegular.textStyle,
                        color = FestiCoreSemanticColor.statusNegative.color,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationLoading() {
    Column(
        Modifier.fillMaxWidth().padding(FestiCoreSpacing.paddingP16)
            .clearAndSetSemantics { contentDescription = "알림 설정을 불러오는 중" },
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP24),
    ) {
        repeat(SKELETON_COUNT) {
            FCSkeletonView(
                shape = FCSkeletonShape.Round(cornerRadius = FestiCoreRadius.r16),
                modifier = Modifier.fillMaxWidth().height(SkeletonHeight),
            )
        }
    }
}

@Composable
private fun NotificationLoadFailure(
    detail: String?,
    showsRetry: Boolean,
    onRetry: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(FestiCoreSpacing.paddingP16),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "알림 설정을 불러오지 못했어요",
            style = FestiCoreTextStyle.baseBodyRegular.textStyle,
            color = FestiCoreSemanticColor.labelNeutral.color,
        )
        // 기기 등록을 쓸 수 없는 경우(Android 한정)는 이유를 함께 보인다.
        detail?.let {
            Text(it, style = FestiCoreTextStyle.baseFootnoteRegular.textStyle, color = FestiCoreSemanticColor.labelAssistive.color)
        }
        if (showsRetry) FCButton("다시 시도", style = FCButtonStyle.Secondary, size = FCButtonSize.Medium, onClick = onRetry)
    }
}

// iOS NotificationSettingsView 스켈레톤(3개, 높이 112 리터럴).
private const val SKELETON_COUNT = 3
private val SkeletonHeight = 112.dp

@Composable
private fun NotificationGroup(
    title: String,
    rows: List<Pair<String, NotificationSetting>>,
    footnote: String,
    values: Map<NotificationSetting, Boolean>,
    deviceOff: Boolean,
    onToggle: (NotificationSetting, Boolean) -> Unit,
) {
    SettingsSection(title = title, footnote = footnote) {
        rows.forEachIndexed { index, (label, key) ->
            if (index > 0) SettingsRowDivider()
            FCListRow(
                label = label,
                isOn = !deviceOff && values[key] == true,
                onIsOnChange = { onToggle(key, it) },
                enabled = !deviceOff,
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun NotificationEnabledPreview() {
    NotificationSettingsContent(
        state = NotificationSettingsState(
            values = NotificationSetting.entries.associateWith {
                true
            },
        ),
        notificationsEnabled = true,
    )
}

@androidx.compose.ui.tooling.preview.Preview
@androidx.compose.runtime.Composable
private fun NotificationDisabledPreview() {
    NotificationSettingsContent(
        state = NotificationSettingsState(
            values = NotificationSetting.entries.associateWith {
                true
            },
        ),
        notificationsEnabled = false,
    )
}
