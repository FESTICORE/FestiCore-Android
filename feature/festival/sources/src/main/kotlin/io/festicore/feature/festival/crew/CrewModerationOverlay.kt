package io.festicore.feature.festival.crew

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.festicore.domain.festival.moderation.CrewReportReason
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.list.FCListRow
import io.festicore.ui.designkit.component.modal.FCSheet
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.component.popup.FCDialogTextAlign
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import io.festicore.ui.sharedui.sheet.FCReportSheet

@Composable
internal fun CrewModerationOverlay(
    destination: CrewDestination.Moderation?,
    sending: Boolean = false,
    onDismiss: () -> Unit = {},
    onReportTapped: () -> Unit = {},
    onBlockTapped: () -> Unit = {},
    onReasonSelected: (CrewReportReason) -> Unit = {},
    onReportSubmitted: () -> Unit = {},
    onBlockConfirmed: () -> Unit = {},
) {
    val sheet = destination?.takeIf { it is CrewDestination.Moderation.MemberMenu || it is CrewDestination.Moderation.Report }
    FCSheet(item = sheet, isDismissible = !sending, onDismissRequest = onDismiss) { item ->
        when (item) {
            is CrewDestination.Moderation.MemberMenu -> MemberMenu(item.member, onReportTapped, onBlockTapped)

            is CrewDestination.Moderation.Report -> FCReportSheet(
                selection = item.reason?.let(CrewReportReason.entries::indexOf),
                options = CrewReportReason.entries.map { reason ->
                    when (reason) {
                        CrewReportReason.Nickname -> "닉네임이 불쾌해요"
                        CrewReportReason.Harassment -> "괴롭히거나 사칭해요"
                        CrewReportReason.Other -> "기타"
                    }
                },
                onSelect = { onReasonSelected(CrewReportReason.entries[it]) },
                onSubmit = { onReportSubmitted() },
            )

            else -> Unit
        }
    }
    when (destination) {
        is CrewDestination.Moderation.ReportReceived -> {
            val canBlock = !destination.member.isLeader
            FCDialog(
                item = FCDialogItem(
                    title = "신고를 접수했어요",
                    message = if (canBlock) {
                        "운영팀이 확인할게요. 이 크루원을 더 보고 싶지 않다면 차단할 수 있어요."
                    } else {
                        "운영팀이 확인할게요."
                    },
                    confirmTitle = if (canBlock) "차단하기" else "닫기",
                    cancelTitle = "닫기".takeIf { canBlock },
                    onConfirm = if (canBlock) onBlockConfirmed else onDismiss,
                ),
                onDismiss = onDismiss,
                textAlign = FCDialogTextAlign.Center,
                confirmStyle = if (canBlock) FCButtonStyle.Negative else FCButtonStyle.Primary,
                dismissOnConfirm = false,
            )
        }

        is CrewDestination.Moderation.ConfirmBlock -> FCDialog(
            item = FCDialogItem(
                title = "${destination.member.nickname}님을 차단할까요?",
                message = "${destination.member.nickname}님의 상태와 모여! 알림을 받지 않아요.\n상대에게는 알리지 않으며,\n내 상태는 상대에게 계속 보여요.",
                confirmTitle = "차단하기",
                onConfirm = onBlockConfirmed,
            ),
            onDismiss = onDismiss,
            textAlign = FCDialogTextAlign.Center,
            confirmStyle = FCButtonStyle.Negative,
            dismissOnConfirm = false,
        )

        else -> Unit
    }
}

/** iOS `FestivalCrewView.memberModerationSheet` 제목 줄 높이 · 아래로 내린 양, "차단하기" 줄 높이(리터럴). */
private val MemberMenuTitleHeight = 48.dp
private val MemberMenuTitleOffset = 4.dp
private val MemberMenuBlockRowHeight = 56.dp

/**
 * Figma S16 E · G 크루원 메뉴(iOS `memberModerationSheet`). 시트 기본 간격(16)을 위로 당겨 제목을 손잡이 바로 아래 48 줄에 둔다.
 * "신고하기"는 화살표 있는 목록 줄, "차단하기"는 Status/Negative 글자 줄이다. 크루장은 차단 줄이 없다.
 */
@Composable
private fun MemberMenu(
    member: CrewPresentation.Member,
    onReportTapped: () -> Unit,
    onBlockTapped: () -> Unit,
) {
    Column(
        modifier =
            Modifier.fillMaxWidth().layout { measurable, constraints ->
                // iOS `.padding(.top, -16)`: 시트 세로 간격만큼 위로 올리고 그만큼 높이를 줄인다.
                val pull = FestiCoreSpacing.paddingP16.roundToPx()
                val placeable = measurable.measure(constraints)
                layout(placeable.width, (placeable.height - pull).coerceAtLeast(0)) { placeable.place(0, -pull) }
            },
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(MemberMenuTitleHeight).padding(horizontal = FestiCoreSpacing.paddingP16),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = if (member.isLeader) "${member.nickname} · 크루장" else member.nickname,
                modifier = Modifier.offset(y = MemberMenuTitleOffset).semantics { heading() },
                style = FestiCoreTextStyle.baseHeadlineBold.textStyle,
                color = FestiCoreSemanticColor.labelNormal.color,
            )
        }
        FCListRow(label = "신고하기", modifier = Modifier.fillMaxWidth(), onClick = onReportTapped)
        if (!member.isLeader) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(MemberMenuBlockRowHeight)
                        .clickable(role = Role.Button, onClick = onBlockTapped)
                        .padding(horizontal = FestiCoreSpacing.paddingP16),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "차단하기",
                    style = FestiCoreTextStyle.baseBodyRegular.textStyleWithoutLineBox,
                    color = FestiCoreSemanticColor.statusNegative.color,
                )
            }
        }
        Text(
            text = if (member.isLeader) {
                "크루장은 차단할 수 없어요. 신고는 상대에게 알려지지 않아요."
            } else {
                "신고와 차단은 상대에게 알려지지 않아요."
            },
            modifier = Modifier.padding(horizontal = FestiCoreSpacing.paddingP16, vertical = FestiCoreSpacing.paddingP8),
            style = FestiCoreTextStyle.baseCaption1Regular.textStyle,
            color = FestiCoreSemanticColor.labelAssistive.color,
        )
    }
}
