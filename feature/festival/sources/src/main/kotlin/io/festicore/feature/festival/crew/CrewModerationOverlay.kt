package io.festicore.feature.festival.crew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.festicore.domain.festival.moderation.CrewReportReason
import io.festicore.ui.designkit.R
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.modal.FCSheet
import io.festicore.ui.designkit.component.popup.FCDialog
import io.festicore.ui.designkit.component.popup.FCDialogItem
import io.festicore.ui.designkit.component.popup.FCDialogTextAlign
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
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

@Composable
private fun MemberMenu(
    member: CrewPresentation.Member,
    onReportTapped: () -> Unit,
    onBlockTapped: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(
            start = FestiCoreSpacing.paddingP16,
            end = FestiCoreSpacing.paddingP16,
            bottom = FestiCoreSpacing.paddingP16,
        ),
        verticalArrangement = Arrangement.spacedBy(MenuTitleSpacing),
    ) {
        Text(
            text = if (member.isLeader) "${member.nickname} · 크루장" else member.nickname,
            style = FestiCoreTextStyle.baseHeadlineBold.textStyle,
            color = FestiCoreSemanticColor.labelNormal.color,
        )
        MenuRow("신고하기", R.drawable.ic_triangle_exclamation_16, isLast = member.isLeader, onClick = onReportTapped)
        if (!member.isLeader) {
            MenuRow("차단하기", R.drawable.ic_circle_xmark, isLast = true, onClick = onBlockTapped)
        }
        Text(
            text = if (member.isLeader) {
                "크루장은 차단할 수 없어요. 신고는 상대에게 알려지지 않아요."
            } else {
                "신고와 차단은 상대에게 알려지지 않아요."
            },
            style = FestiCoreTextStyle.baseCaption1Regular.textStyle,
            color = FestiCoreSemanticColor.labelAssistive.color,
        )
    }
}
