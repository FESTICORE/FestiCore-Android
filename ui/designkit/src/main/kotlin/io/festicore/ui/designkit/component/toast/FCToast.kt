package io.festicore.ui.designkit.component.toast

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyleWithoutLineBox
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

private val IconSize = 16.dp

/** 화면 위쪽 토스트의 상단 여백(iOS 목록·크루 `padding(.top, 30)`). */
private val TopInset = 30.dp
private const val ANIMATION_MILLIS = 250

/** 토스트가 나타나는 가장자리. [Top]은 위에서 내려오고 [Bottom]은 아래에서 올라온다(iOS `.move(edge:)`). */
enum class FCToastEdge { Top, Bottom }

/** 토스트 한 건. 같은 문구도 새로 띄울 수 있게 인스턴스마다 다른 값으로 본다(iOS `id = UUID()`). */
class FCToastItem(
    @param:DrawableRes val icon: Int?,
    val message: String,
    /** 아이콘 색. null이면 [FCToast] 기본색이다(iOS `iconColor(_:)`). */
    val iconColor: Color? = null,
)

/** 화면에 표시하는 짧은 알림. [iconColor]는 iOS `iconColor(_:)` 설정이다. */
@Composable
fun FCToast(
    item: FCToastItem,
    modifier: Modifier = Modifier,
    iconColor: Color = FestiCoreSemanticColor.staticWhite.color,
) {
    Row(
        modifier =
            modifier
                .semantics(mergeDescendants = true) {}
                .background(FestiCoreSemanticColor.staticalphaBlack80.color, RoundedCornerShape(FestiCoreRadius.r12))
                .padding(vertical = FestiCoreSpacing.paddingP12, horizontal = FestiCoreSpacing.paddingP16),
        horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item.icon?.let { icon ->
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(IconSize),
                colorFilter = ColorFilter.tint(iconColor),
            )
        }
        BasicText(
            text = item.message,
            style = FestiCoreTextStyle.baseFootnoteMedium.textStyleWithoutLineBox.copy(color = FestiCoreSemanticColor.staticWhite.color),
        )
    }
}

/**
 * [item]이 있으면 [content] 아래 안전 영역에 토스트를 띄우고
 * [duration] 뒤 `onItemChange(null)`로 비운다. 그 사이 다른 아이템으로 바뀌면 새 아이템 기준으로 다시 잰다.
 */
@Composable
fun FCToastHost(
    item: FCToastItem?,
    onItemChange: (FCToastItem?) -> Unit,
    modifier: Modifier = Modifier,
    duration: Duration = 2.seconds,
    edge: FCToastEdge = FCToastEdge.Bottom,
    content: @Composable () -> Unit,
) {
    val currentOnItemChange by rememberUpdatedState(onItemChange)
    val currentItem by rememberUpdatedState(item)
    Box(modifier = modifier) {
        content()
        AnimatedContent(
            targetState = item,
            modifier = Modifier.align(edge.alignment).toastPadding(edge),
            transitionSpec = {
                val spec = tween<Float>(ANIMATION_MILLIS, easing = EaseOut)
                (slideInVertically(tween(ANIMATION_MILLIS, easing = EaseOut)) { edge.offset(it) } + fadeIn(spec)) togetherWith
                    (slideOutVertically(tween(ANIMATION_MILLIS, easing = EaseOut)) { edge.offset(it) } + fadeOut(spec))
            },
            contentAlignment = edge.alignment,
            label = "FCToast",
        ) { shown ->
            if (shown != null) FCToast(shown, iconColor = shown.iconColor ?: FestiCoreSemanticColor.staticWhite.color)
        }
    }
    if (item != null) {
        LaunchedEffect(item) {
            delay(duration)
            if (currentItem === item) currentOnItemChange(null)
        }
    }
}

/** 만료를 화면 상태가 관리하는 토스트. 호출자는 하단에 배치하고 퇴장 중 마지막 내용을 유지한다. */
@Composable
fun FCToastOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    edge: FCToastEdge = FCToastEdge.Bottom,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.toastPadding(edge),
        enter =
            slideInVertically(tween(ANIMATION_MILLIS, easing = EaseOut)) { edge.offset(it) } +
                fadeIn(tween(ANIMATION_MILLIS, easing = EaseOut)),
        exit =
            slideOutVertically(tween(ANIMATION_MILLIS, easing = EaseOut)) { edge.offset(it) } +
                fadeOut(tween(ANIMATION_MILLIS, easing = EaseOut)),
    ) {
        content()
    }
}

private val FCToastEdge.alignment: Alignment
    get() = if (this == FCToastEdge.Top) Alignment.TopCenter else Alignment.BottomCenter

private fun FCToastEdge.offset(fullHeight: Int): Int = if (this == FCToastEdge.Top) -fullHeight else fullHeight

@Composable
private fun Modifier.toastPadding(edge: FCToastEdge): Modifier = when (edge) {
    FCToastEdge.Top ->
        windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = FestiCoreSpacing.paddingP16)
            .padding(top = TopInset)

    FCToastEdge.Bottom ->
        windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(horizontal = FestiCoreSpacing.paddingP16)
            .padding(bottom = FestiCoreSpacing.paddingP16)
}
