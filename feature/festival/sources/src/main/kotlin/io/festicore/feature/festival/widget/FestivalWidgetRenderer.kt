package io.festicore.feature.festival.widget

import android.app.PendingIntent
import android.content.Context
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import io.festicore.domain.festival.widget.FestivalWidgetPresentation
import io.festicore.domain.festival.widget.WidgetPhase
import io.festicore.feature.festival.sources.R
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor

internal enum class FestivalWidgetSize { Small, Medium, Large }
internal fun createWidgetViews(
    context: Context,
    model: FestivalWidgetPresentation,
    size: FestivalWidgetSize,
    open: PendingIntent,
): RemoteViews {
    if (model.phase == WidgetPhase.NoPack) return createNoPackWidgetViews(context, size, open)
    val small = size == FestivalWidgetSize.Small
    val large = size == FestivalWidgetSize.Large
    val ink = FestiCoreSemanticColor.staticInk.light.toArgb()
    val lime = FestiCoreSemanticColor.staticLime.light.toArgb()
    val white = FestiCoreSemanticColor.staticWhite.light.toArgb()
    val assistive = FestiCoreSemanticColor.staticalphaBlack60.light.toArgb()
    fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
    return RemoteViews(context.packageName, R.layout.festival_widget).apply {
        setInt(R.id.widget_root, "setBackgroundColor", lime)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setViewOutlinePreferredRadius(R.id.widget_root, FestiCoreRadius.r24.value, TypedValue.COMPLEX_UNIT_DIP)
            setViewOutlinePreferredRadius(R.id.widget_chip, FestiCoreRadius.r4.value, TypedValue.COMPLEX_UNIT_DIP)
        }
        // Figma Widget 본문 패딩: Small 12/14/12/4, Medium 14/12/14/4, Large 16/16/16/8
        val horizontal = when (size) {
            FestivalWidgetSize.Small -> 12
            FestivalWidgetSize.Medium -> 14
            FestivalWidgetSize.Large -> 16
        }
        val top = when (size) {
            FestivalWidgetSize.Small -> 14
            FestivalWidgetSize.Medium -> 12
            FestivalWidgetSize.Large -> 16
        }
        setViewPadding(R.id.widget_body, dp(horizontal), dp(top), dp(horizontal), dp(if (large) 8 else 4))
        // Small은 Ink 칩, Medium·Large는 Pretendard Bold 상단 줄
        val eyebrow = widgetEyebrow(model.phase)
        setViewVisibility(R.id.widget_chip, if (small) View.VISIBLE else View.GONE)
        setTextViewText(R.id.widget_chip, eyebrow)
        setInt(R.id.widget_chip, "setBackgroundColor", ink)
        setTextColor(R.id.widget_chip, white)
        setViewVisibility(R.id.widget_top_line, if (small) View.GONE else View.VISIBLE)
        setTextViewText(R.id.widget_top_line, if (model.phase == WidgetPhase.GoingHome) "$eyebrow · 종료 1시간 전" else eyebrow)
        setTextViewTextSize(R.id.widget_top_line, TypedValue.COMPLEX_UNIT_SP, if (large) 10f else 9f)
        setTextColor(R.id.widget_top_line, ink)
        // Figma Widget 히어로: Bagel 30/34/44, Small만 두 줄
        setImageViewBitmap(
            R.id.widget_title_image,
            widgetHeadingBitmap(
                context,
                model.title,
                widthDp = if (small) 120 else 230,
                textSp = when (size) {
                    FestivalWidgetSize.Small -> 30f
                    FestivalWidgetSize.Medium -> 34f
                    FestivalWidgetSize.Large -> 44f
                },
                maxLines = if (small) 2 else 1,
                fitHeightDp = when (size) {
                    FestivalWidgetSize.Small -> 72
                    FestivalWidgetSize.Medium -> 44
                    FestivalWidgetSize.Large -> 60
                },
            ),
        )
        setViewPadding(R.id.widget_title_image, 0, dp(if (small || large) 6 else 2), 0, 0)
        setTextViewText(R.id.widget_subtitle, model.subtitle)
        setTextColor(R.id.widget_subtitle, ink)
        setViewVisibility(R.id.widget_subtitle, if (small || model.subtitle.isBlank()) View.GONE else View.VISIBLE)
        setTextViewText(R.id.widget_info, model.info)
        setTextColor(R.id.widget_info, assistive)
        setViewVisibility(R.id.widget_info, if (small || model.info.isBlank()) View.GONE else View.VISIBLE)
        setViewVisibility(R.id.widget_rows_heading, if (large && model.rows.isNotEmpty()) View.VISIBLE else View.GONE)
        setTextViewText(R.id.widget_rows_heading, widgetRowsHeading(model.phase))
        setTextColor(R.id.widget_rows_heading, assistive)
        removeAllViews(R.id.widget_rows)
        if (large) {
            model.rows.take(4).forEach { row ->
                addView(
                    R.id.widget_rows,
                    RemoteViews(context.packageName, R.layout.festival_widget_row).apply {
                        setTextViewText(R.id.widget_row, row)
                        setTextColor(R.id.widget_row, ink)
                        setOnClickPendingIntent(R.id.widget_row, open)
                    },
                )
            }
        }
        // Figma Widget · Components 반짝이: 크기와 오른쪽 위 여백(top/end)
        listOf(R.id.widget_sparkle, R.id.widget_sparkle_small).forEach { setInt(it, "setColorFilter", ink) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sparkles = when (size) {
                FestivalWidgetSize.Small -> listOf(intArrayOf(22, 12, 14), intArrayOf(10, 40, 40))
                FestivalWidgetSize.Medium -> listOf(intArrayOf(26, 22, 16), intArrayOf(12, 66, 44))
                FestivalWidgetSize.Large -> listOf(intArrayOf(34, 26, 22), intArrayOf(14, 76, 32))
            }
            listOf(R.id.widget_sparkle, R.id.widget_sparkle_small).zip(sparkles).forEach { (id, spec) ->
                setViewLayoutWidth(id, spec[0].toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                setViewLayoutHeight(id, spec[0].toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                setViewLayoutMargin(id, RemoteViews.MARGIN_TOP, spec[1].toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                setViewLayoutMargin(id, RemoteViews.MARGIN_END, spec[2].toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            }
        }
        // Figma Widget Bar: Static/Ink 바, 높이 34/44, 흰 Pretendard Bold 11/12
        setTextViewText(R.id.widget_footer, model.footer)
        setInt(R.id.widget_footer, "setBackgroundColor", ink)
        setTextColor(R.id.widget_footer, white)
        setTextViewTextSize(R.id.widget_footer, TypedValue.COMPLEX_UNIT_SP, if (large) 12f else 11f)
        setInt(R.id.widget_footer, "setMinimumHeight", dp(if (large) 44 else 34))
        setViewPadding(R.id.widget_footer, dp(horizontal), 0, dp(horizontal), 0)
        setOnClickPendingIntent(R.id.widget_root, open)
        setOnClickPendingIntent(R.id.widget_footer, open)
        setContentDescription(
            R.id.widget_root,
            listOf(model.title, model.subtitle, model.info, model.footer).filter {
                it.isNotBlank()
            }.joinToString(", "),
        )
    }
}

/** Figma Widget 상태 머리말(Small 칩 · Medium·Large 상단 줄). */
internal fun widgetEyebrow(phase: WidgetPhase): String = when (phase) {
    WidgetPhase.Playing, WidgetPhase.Unknown -> "NOW PLAYING"
    WidgetPhase.Before -> "UP NEXT"
    WidgetPhase.GoingHome -> "LAST CALL"
    WidgetPhase.Finished -> "SEE YOU"
    WidgetPhase.NoPack, WidgetPhase.Unavailable -> "FESTICORE"
}

/** Figma Widget Large 목록 머리말. */
internal fun widgetRowsHeading(phase: WidgetPhase): String = when (phase) {
    WidgetPhase.Playing, WidgetPhase.Unknown -> "NEXT"
    WidgetPhase.Unavailable -> "정보 확인 필요"
    else -> "TODAY · 내 일정"
}

private fun createNoPackWidgetViews(
    context: Context,
    size: FestivalWidgetSize,
    open: PendingIntent,
): RemoteViews {
    val small = size == FestivalWidgetSize.Small
    val medium = size == FestivalWidgetSize.Medium
    val large = size == FestivalWidgetSize.Large
    val ink = FestiCoreSemanticColor.staticInk.light.toArgb()
    val lime = FestiCoreSemanticColor.staticLime.light.toArgb()
    val white = FestiCoreSemanticColor.staticWhite.light.toArgb()
    val title = if (small) "팩을\n받아요" else "페스티벌 고르기"
    val subtitle = when (size) {
        FestivalWidgetSize.Small -> ""
        FestivalWidgetSize.Medium -> "팩을 받으면 여기에 무대가 떠요"
        FestivalWidgetSize.Large -> "팩을 받으면 지금 무대 · 다음 내 일정 ·\n크루가 여기에 떠요.\n오프라인에서도 그대로 보여요."
    }
    val action = when (size) {
        FestivalWidgetSize.Small -> "탭해서 페스티벌 고르기"
        FestivalWidgetSize.Medium -> "탭해서 시작하기"
        FestivalWidgetSize.Large -> "탭하면 페스티벌 목록으로 가요"
    }
    val horizontal = when (size) {
        FestivalWidgetSize.Small -> 12
        FestivalWidgetSize.Medium -> 14
        FestivalWidgetSize.Large -> 16
    }
    fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
    return RemoteViews(context.packageName, R.layout.festival_widget_no_pack).apply {
        setInt(R.id.widget_root, "setBackgroundColor", lime)
        setInt(R.id.widget_no_pack_brand_chip, "setBackgroundColor", ink)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setViewOutlinePreferredRadius(R.id.widget_root, FestiCoreRadius.r24.value, TypedValue.COMPLEX_UNIT_DIP)
            setViewOutlinePreferredRadius(R.id.widget_no_pack_brand_chip, FestiCoreRadius.r4.value, TypedValue.COMPLEX_UNIT_DIP)
        }
        setViewPadding(R.id.widget_no_pack_body, dp(horizontal), dp(if (small || large) 16 else 12), dp(horizontal), 0)
        setViewVisibility(R.id.widget_no_pack_brand_chip, if (small) View.VISIBLE else View.GONE)
        setViewVisibility(R.id.widget_no_pack_brand, if (small) View.GONE else View.VISIBLE)
        setTextColor(R.id.widget_no_pack_brand_chip, white)
        setTextColor(R.id.widget_no_pack_brand, ink)
        setTextViewTextSize(R.id.widget_no_pack_brand, TypedValue.COMPLEX_UNIT_SP, if (large) 10f else 9f)
        setImageViewBitmap(
            R.id.widget_title_image,
            widgetHeadingBitmap(
                context,
                title,
                widthDp = when (size) {
                    FestivalWidgetSize.Small -> 120
                    FestivalWidgetSize.Medium -> 222
                    FestivalWidgetSize.Large -> 230
                },
                textSp = when (size) {
                    FestivalWidgetSize.Small -> 30f
                    FestivalWidgetSize.Medium -> 34f
                    FestivalWidgetSize.Large -> 38f
                },
                maxLines = if (small) 2 else 1,
                fitHeightDp = when (size) {
                    FestivalWidgetSize.Small -> 62
                    FestivalWidgetSize.Medium -> 46
                    FestivalWidgetSize.Large -> 62
                },
            ),
        )
        setViewPadding(R.id.widget_title_image, 0, dp(if (large) 14 else 6), 0, 0)
        setViewVisibility(R.id.widget_no_pack_hint, if (medium) View.VISIBLE else View.GONE)
        if (medium) {
            setImageViewBitmap(R.id.widget_no_pack_hint, widgetHeadingBitmap(context, subtitle, 222, 14f, 1, fitHeightDp = 22))
        }
        setViewVisibility(R.id.widget_subtitle, if (large) View.VISIBLE else View.GONE)
        setTextViewText(R.id.widget_subtitle, subtitle)
        setTextColor(R.id.widget_subtitle, FestiCoreSemanticColor.staticalphaBlack60.light.toArgb())
        setViewVisibility(R.id.widget_no_pack_sparkle_third, if (medium) View.VISIBLE else View.GONE)
        setViewVisibility(R.id.widget_no_pack_sparkle_large, if (large) View.VISIBLE else View.GONE)
        setViewVisibility(R.id.widget_no_pack_sparkle, if (large) View.GONE else View.VISIBLE)
        setViewVisibility(R.id.widget_no_pack_sparkle_small, if (large) View.GONE else View.VISIBLE)
        setViewVisibility(R.id.widget_no_pack_sparkle_large_accent, if (large) View.VISIBLE else View.GONE)
        listOf(
            R.id.widget_no_pack_sparkle,
            R.id.widget_no_pack_sparkle_small,
            R.id.widget_no_pack_sparkle_third,
            R.id.widget_no_pack_sparkle_large,
            R.id.widget_no_pack_sparkle_large_accent,
        ).forEach { setInt(it, "setColorFilter", ink) }
        setInt(R.id.widget_no_pack_footer_bar, "setBackgroundColor", ink)
        setInt(R.id.widget_no_pack_footer_bar, "setMinimumHeight", dp(if (large) 44 else 34))
        setViewPadding(R.id.widget_no_pack_footer_bar, dp(horizontal), 0, dp(horizontal), 0)
        setViewVisibility(R.id.widget_no_pack_chevron, if (large) View.VISIBLE else View.GONE)
        setInt(R.id.widget_no_pack_chevron, "setColorFilter", white)
        setTextViewText(R.id.widget_footer, action)
        setTextColor(R.id.widget_footer, white)
        setTextViewTextSize(R.id.widget_footer, TypedValue.COMPLEX_UNIT_SP, if (large) 12f else 11f)
        setOnClickPendingIntent(R.id.widget_root, open)
        setContentDescription(
            R.id.widget_root,
            listOf("FESTICORE", title.replace('\n', ' '), subtitle, action)
                .filter { it.isNotBlank() }.joinToString(", "),
        )
    }
}
