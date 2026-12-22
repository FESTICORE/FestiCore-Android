package io.festicore.feature.bearer.board

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.ui.designkit.R
import io.festicore.ui.designkit.component.action.FCButton
import io.festicore.ui.designkit.component.action.FCButtonSize
import io.festicore.ui.designkit.component.action.FCButtonStyle
import io.festicore.ui.designkit.component.label.rememberReduceMotion
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreState
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import java.text.NumberFormat
import java.time.Instant
import java.util.Locale

// Figma Bearer Now Card: 원 232, 정적 링 192 · 152, 가운데 112, 시작 전 · 종료 링 168
private val ButtonArea = 232.dp
private val MiddleRing = 192.dp
private val InnerRing = 152.dp
private val CoreSize = 112.dp
private val StateRing = 168.dp
private val CoreBorder = 1.5.dp
private val FlagIconSize = 36.dp
private val DashLength = 6.dp
private const val RIPPLE_MILLIS = 1_800
private const val RIPPLE_START_SCALE = 0.5f
internal const val RIPPLE_TEST_TAG = "BearerRipple"
private const val CORE_BORDER_ALPHA = 0.6f
private const val RIPPLE_ALPHA = 0.12f
private const val OUTER_ALPHA = 0.08f
private const val MIDDLE_ALPHA = 0.14f
private const val INNER_ALPHA = 0.24f

internal data class BearerNowCardText(
    val label: String,
    val title: String,
    val meta: String,
)

/** Figma S09 지금 카드의 머리 글자(A · E · H · J · G · I). */
internal fun nowCardText(
    state: BearerBoardState,
    current: BearerBoardCurrent,
    followerCount: Int,
    now: Instant,
): BearerNowCardText {
    val time = relativeText(current.updatedAt, now)
    return when (current.lifecycle) {
        BearerFlagLifecycle.Scheduled ->
            BearerNowCardText(
                label = "시작 전",
                title = "오늘 깃발을 올려볼까요?",
                meta = "아직 올리지 않았어요 · 팔로워 ${NumberFormat.getIntegerInstance(Locale.KOREA).format(followerCount)}명이 기다려요",
            )

        BearerFlagLifecycle.Ended -> {
            // 내린 뒤에는 지금 위치가 비어 있어 마지막 위치를 쓴다.
            val position = state.lastPosition(current)
            val zone = position?.zoneLabel ?: state.zoneName(position?.zoneId)
            BearerNowCardText(
                label = "오늘 활동",
                title = "오늘 깃발을 내렸어요",
                meta = listOfNotNull(zone?.let { "마지막 위치 · $it" }, time).joinToString(" · "),
            )
        }

        BearerFlagLifecycle.Active, BearerFlagLifecycle.Resting -> {
            val other = state.changedByOtherBearer
            val activity = current.activity?.title
            val meta =
                when {
                    state.pending.isNotEmpty() && (state.isOffline || state.isSendPaused) ->
                        listOfNotNull(activity, "전송 대기 중", "연결되면 바로 올라가요").joinToString(" · ")

                    current.lifecycle == BearerFlagLifecycle.Resting -> "쉬는 중 · $time · 팔로워에게 쉬는 중으로 보여요"

                    else -> {
                        val by = other?.let { it.nickname.ifEmpty { "공동 기수" }.withIga() + " " }.orEmpty()
                        listOfNotNull(activity, "$by${changedTimeText(current.updatedAt, now)} 올렸어요").joinToString(" · ")
                    }
                }
            BearerNowCardText(label = "지금 위치", title = state.zoneName(current) ?: "아직 고른 위치가 없어요", meta = meta)
        }
    }
}

@Composable
internal fun BearerNowCard(
    state: BearerBoardState,
    current: BearerBoardCurrent,
    followerCount: Int,
    now: Instant,
    callbacks: BearerBoardCallbacks,
    modifier: Modifier = Modifier,
) {
    val text = nowCardText(state, current, followerCount, now)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(FestiCoreSemanticColor.backgroundElevated.color, RoundedCornerShape(FestiCoreRadius.r20))
                .padding(FestiCoreSpacing.paddingP20),
        verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.marginM12),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(FestiCoreSpacing.marginM4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CardText(text.label, FestiCoreTextStyle.baseFootnoteMedium, FestiCoreSemanticColor.labelNeutral)
            CardText(text.title, FestiCoreTextStyle.baseTitle2Bold, FestiCoreSemanticColor.labelStrong)
            CardText(text.meta, FestiCoreTextStyle.baseFootnoteRegular, FestiCoreSemanticColor.labelAssistive)
        }
        when (current.lifecycle) {
            BearerFlagLifecycle.Active, BearerFlagLifecycle.Resting -> {
                PostButton(isAnimated = current.lifecycle == BearerFlagLifecycle.Active, onClick = callbacks.onZoneTapped)
                // 원 버튼의 읽기 라벨과 같아 따로 읽지 않는다.
                CardText("위치 올리기", FestiCoreTextStyle.baseBodyBold, FestiCoreSemanticColor.labelStrong, Modifier.clearAndSetSemantics {})
                CardText("누르면 존을 고르고 바로 팔로워에게 알려요", FestiCoreTextStyle.baseFootnoteRegular, FestiCoreSemanticColor.labelAssistive)
            }

            BearerFlagLifecycle.Scheduled -> {
                StateCircle(isDashed = true)
                FCButton("깃발 올리기", style = FCButtonStyle.Accent, size = FCButtonSize.Medium, onClick = callbacks.onRaiseTapped)
                CardText("올리면 팔로워에게 알림이 가요", FestiCoreTextStyle.baseFootnoteRegular, FestiCoreSemanticColor.labelAssistive)
            }

            BearerFlagLifecycle.Ended -> {
                val used = state.restartUsedToday
                StateCircle(isDashed = false)
                FCButton(
                    "다시 시작하기",
                    modifier = Modifier.alpha(if (used) FestiCoreState.disabledOpacity else 1f),
                    style = FCButtonStyle.Inverse,
                    size = FCButtonSize.Medium,
                    isEnabled = !used,
                    onClick = callbacks.onRestartTapped,
                )
                CardText(
                    if (used) {
                        "오늘은 이미 다시 시작했어요\n내일 다시 올릴 수 있어요"
                    } else {
                        "오늘 1번 더 시작할 수 있어요\n공연 끝나고 2시간 뒤 자동으로 내려가요"
                    },
                    FestiCoreTextStyle.baseFootnoteRegular,
                    FestiCoreSemanticColor.labelAssistive,
                )
            }
        }
    }
}

@Composable
private fun CardText(
    text: String,
    style: FestiCoreTextStyle,
    color: FestiCoreSemanticColor,
    modifier: Modifier = Modifier,
) {
    BasicText(text = text, modifier = modifier, style = style.textStyle.copy(color = color.color, textAlign = TextAlign.Center))
}

/** 큰 원형 "위치 올리기". 파장은 활동 중에만 움직이고, 시스템 애니메이션을 끄면 움직이지 않는다. */
@Composable
private fun PostButton(isAnimated: Boolean, onClick: () -> Unit) {
    val lime = FestiCoreSemanticColor.staticLime.color
    val reduceMotion = rememberReduceMotion()
    Box(
        modifier =
            Modifier
                .size(ButtonArea)
                .clip(CircleShape)
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = "위치 올리기" },
        contentAlignment = Alignment.Center,
    ) {
        // Figma S09 E: 움직이지 않을 때도 바깥 파장 원(232, 12%)은 그린다.
        if (isAnimated &&
            !reduceMotion
        ) {
            Ripple()
        } else {
            Box(Modifier.size(ButtonArea).background(lime.copy(alpha = RIPPLE_ALPHA), CircleShape))
        }
        Box(Modifier.size(ButtonArea).background(lime.copy(alpha = OUTER_ALPHA), CircleShape))
        Box(Modifier.size(MiddleRing).background(lime.copy(alpha = MIDDLE_ALPHA), CircleShape))
        Box(Modifier.size(InnerRing).background(lime.copy(alpha = INNER_ALPHA), CircleShape))
        Box(
            modifier =
                Modifier
                    .size(CoreSize)
                    .background(FestiCoreSemanticColor.backgroundElevated.color, CircleShape)
                    .border(CoreBorder, lime.copy(alpha = CORE_BORDER_ALPHA), CircleShape),
            contentAlignment = Alignment.Center,
        ) { FlagIcon(FestiCoreSemanticColor.staticLime) }
    }
}

@Composable
private fun Ripple() {
    val lime = FestiCoreSemanticColor.staticLime.color
    val progress by
        rememberInfiniteTransition(label = "BearerRipple").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(RIPPLE_MILLIS, easing = LinearEasing), RepeatMode.Restart),
            label = "progress",
        )
    // 그리기 단계에서만 값을 읽어 다시 구성하지 않는다.
    Canvas(Modifier.size(ButtonArea).testTag(RIPPLE_TEST_TAG)) {
        val scale = RIPPLE_START_SCALE + (1f - RIPPLE_START_SCALE) * progress
        drawCircle(lime, radius = size.minDimension / 2 * scale, alpha = RIPPLE_ALPHA * (1f - progress))
    }
}

/** 시작 전은 라임 점선 링, 오늘 종료는 회색 실선 링. 파장 · 모션 없음. */
@Composable
private fun StateCircle(isDashed: Boolean) {
    val ring = if (isDashed) FestiCoreSemanticColor.staticLime.color else FestiCoreSemanticColor.lineNormal.color
    Box(modifier = Modifier.size(ButtonArea), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(StateRing)) {
            val dash = DashLength.toPx()
            drawCircle(
                color = ring,
                radius = size.minDimension / 2 - CoreBorder.toPx() / 2,
                center = Offset(size.width / 2, size.height / 2),
                style = Stroke(
                    width = CoreBorder.toPx(),
                    pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(dash, dash)) else null,
                ),
            )
        }
        Box(
            modifier =
                Modifier
                    .size(CoreSize)
                    .background(
                        if (isDashed) FestiCoreSemanticColor.backgroundElevated.color else FestiCoreSemanticColor.fillNormal.color,
                        CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) { FlagIcon(if (isDashed) FestiCoreSemanticColor.staticLime else FestiCoreSemanticColor.labelAssistive) }
    }
}

@Composable
private fun FlagIcon(color: FestiCoreSemanticColor) {
    Image(
        painter = painterResource(R.drawable.ic_flag),
        contentDescription = null,
        modifier = Modifier.size(FlagIconSize),
        colorFilter = ColorFilter.tint(color.color),
    )
}
