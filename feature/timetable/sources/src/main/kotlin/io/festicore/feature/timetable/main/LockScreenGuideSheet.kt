package io.festicore.feature.timetable.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.modal.FCSheet
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle

/** Figma S03 B-1. 첫 내 일정을 넣은 뒤 한 번만 보인다. */
@Composable
internal fun LockScreenGuideSheet(
    isPresented: Boolean,
    onConfirm: () -> Unit,
    onSettings: () -> Unit,
) {
    FCSheet(isPresented = isPresented, onDismissRequest = onConfirm) {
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
                    style = FestiCoreTextStyle.baseCalloutRegular.textStyle.copy(color = FestiCoreSemanticColor.labelNeutral.color),
                )
            }
            LockScreenPreviewCard()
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
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(FestiCoreRadius.r24))
                .background(FestiCoreSemanticColor.staticLime.color)
                .clearAndSetSemantics {},
    ) {
        Column(
            modifier = Modifier.padding(FestiCoreSpacing.paddingP16),
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP4),
        ) {
            BasicText("NOW PLAYING · 리벳 스테이지", style = FestiCoreTextStyle.baseCaption2Bold.textStyle.copy(color = ink))
            BasicText("새벽세시밴드", style = FestiCoreTextStyle.baseTitle1Bold.textStyle.copy(color = ink))
            BasicText("호락호락 · 슬램   크루 3명 슬램존 · 1명 밥", style = FestiCoreTextStyle.baseCaption2Medium.textStyle.copy(color = ink))
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(ink).padding(FestiCoreSpacing.paddingP12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText("다음 내 일정", style = FestiCoreTextStyle.baseCaption2Medium.textStyle.copy(color = white))
                BasicText("NIGHT CORE · 리벳 21:22", style = FestiCoreTextStyle.baseFootnoteBold.textStyle.copy(color = white))
            }
            BasicText(
                "12분 후",
                style = FestiCoreTextStyle.baseTitle2Bold.textStyle.copy(color = FestiCoreSemanticColor.staticLime.color),
            )
        }
    }
}
