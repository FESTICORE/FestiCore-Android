package io.festicore.feature.timetable.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.festicore.ui.designkit.R as DesignR
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.modal.FCSheet
import io.festicore.ui.designkit.component.toast.FCToast
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import io.festicore.ui.sharedui.toast.FCToastItems

private const val PREVIEW_DIM = 0.6f

/** Figma S03 B-1. 공연마다 처음 내 일정에 넣으면 한 번 보인다. */
@Composable
internal fun LockScreenGuideSheet(
    isPresented: Boolean,
    onConfirm: () -> Unit,
    onSettings: () -> Unit,
) {
    // Figma S03 B-1: "넣었어요" 토스트는 시트 바로 위에 붙는다.
    FCSheet(isPresented = isPresented, onDismissRequest = onConfirm, accessory = { FCToast(FCToastItems.scheduleAdded()) }) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(FestiCoreSpacing.paddingP16),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP16),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8)) {
                BasicText(
                    text = "공연 당일, 잠금화면에 떠요",
                    modifier = Modifier.semantics { heading() },
                    style = FestiCoreTextStyle.baseTitle3Bold.textStyle.copy(color = FestiCoreSemanticColor.labelStrong.color),
                )
                BasicText(
                    text = "내 일정에 넣은 공연은 페스티벌 당일 잠금화면에 지금 무대와 남은 시간으로 보여요. 앱을 열지 않아도 확인할 수 있어요.",
                    style = FestiCoreTextStyle.baseCalloutRegular.textStyle.copy(color = FestiCoreSemanticColor.labelAssistive.color),
                )
            }
            LockScreenPreviewCard()
            // Figma는 iOS 허용 창을 미리 알린다. Android는 알림 권한이 꺼져 있을 때를 알린다.
            BasicText(
                text = "알림을 꺼 두면 잠금화면에 뜨지 않아요. 휴대폰 설정에서 FestiCore 알림을 켜면 공연이 끝날 때까지 볼 수 있어요.",
                style = FestiCoreTextStyle.baseFootnoteRegular.textStyle.copy(color = FestiCoreSemanticColor.labelAssistive.color),
            )
            Column(verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8)) {
                FCButton("알겠어요", isFullWidth = true, onClick = onConfirm)
                FCButton("잠금화면 설정 보기", style = FCButtonStyle.Ghost, isFullWidth = true, onClick = onSettings)
            }
        }
    }
}

/** 잠금화면에 어떻게 보이는지 알려 주는 예시 그림. 값은 시안의 예시이고 읽기 도구에서는 숨긴다. */
@Composable
private fun LockScreenPreviewCard() {
    val ink = FestiCoreSemanticColor.staticInk.color
    val white = FestiCoreSemanticColor.staticWhite.color
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(FestiCoreRadius.r24))
                .background(FestiCoreSemanticColor.staticLime.color)
                .clearAndSetSemantics {},
    ) {
        Column {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP4),
            ) {
                BasicText("NOW PLAYING · 리벳 스테이지", style = FestiCoreTextStyle.baseCaption2Bold.textStyle.copy(color = ink, fontSize = 9.sp))
                BasicText("새벽세시밴드", style = FestiCoreTextStyle.pointTitle.textStyle.copy(color = ink, fontSize = 34.sp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    PreviewInfo(DesignR.drawable.ic_flag_16, "호락호락 · 슬램")
                    PreviewInfo(DesignR.drawable.ic_users_24, "크루 3명 슬램존 · 1명 밥")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().background(ink).padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        "다음 내 일정",
                        style = FestiCoreTextStyle.baseCaption2Medium.textStyle.copy(
                            color = white.copy(alpha = PREVIEW_DIM),
                            fontSize = 10.sp,
                        ),
                    )
                    BasicText("NIGHT CORE · 리벳 21:22", style = FestiCoreTextStyle.baseFootnoteBold.textStyle.copy(color = white))
                }
                BasicText(
                    "12분 후",
                    style = FestiCoreTextStyle.pointHeading.textStyle.copy(
                        color = FestiCoreSemanticColor.staticLime.color,
                        fontSize = 24.sp,
                    ),
                )
            }
        }
        Sparkle(size = 24.dp, top = 12.dp, end = 15.dp)
        Sparkle(size = 10.dp, top = 40.dp, end = 45.dp)
    }
}

@Composable
private fun PreviewInfo(@DrawableRes icon: Int, text: String) {
    val ink = FestiCoreSemanticColor.staticInk.color
    Row(horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP4), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(icon), contentDescription = null, Modifier.size(13.dp), colorFilter = ColorFilter.tint(ink))
        BasicText(text, style = FestiCoreTextStyle.baseCaption2Medium.textStyle.copy(color = ink.copy(alpha = PREVIEW_DIM)))
    }
}

/** 홈 위젯과 같은 4각 별 장식. */
@Composable
private fun BoxScope.Sparkle(
    size: Dp,
    top: Dp,
    end: Dp,
) {
    Image(
        painterResource(DesignR.drawable.festival_widget_sparkle),
        contentDescription = null,
        Modifier.align(Alignment.TopEnd).padding(top = top, end = end).size(size),
        colorFilter = ColorFilter.tint(FestiCoreSemanticColor.staticInk.color),
    )
}
