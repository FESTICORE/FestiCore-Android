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
    val ink = FestiCoreSemanticColor.staticInk.light.toArgb()
    val lime = FestiCoreSemanticColor.staticLime.light.toArgb()
    fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
    return RemoteViews(context.packageName, R.layout.festival_widget).apply {
        setInt(R.id.widget_root, "setBackgroundColor", lime)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setViewOutlinePreferredRadius(R.id.widget_root, FestiCoreRadius.r24.value, TypedValue.COMPLEX_UNIT_DIP)
        }
        val horizontal = if (size == FestivalWidgetSize.Large) 16 else 14
        val vertical = if (size == FestivalWidgetSize.Large) 16 else 12
        setViewPadding(R.id.widget_root, dp(horizontal), dp(vertical), dp(horizontal), dp(vertical))
        setViewVisibility(R.id.widget_heading_image, if (size == FestivalWidgetSize.Large) View.VISIBLE else View.GONE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setViewLayoutHeight(R.id.widget_title_image, if (size == FestivalWidgetSize.Large) 56f else 44f, TypedValue.COMPLEX_UNIT_DIP)
        }
        val headingWidth = if (size == FestivalWidgetSize.Small) 122 else 252
        setImageViewBitmap(R.id.widget_heading_image, widgetHeadingBitmap(context, "FESTICORE", headingWidth, 14f, 1))
        setImageViewBitmap(
            R.id.widget_title_image,
            widgetHeadingBitmap(
                context,
                model.title,
                headingWidth,
                if (model.title.length >
                    16
                ) {
                    16f
                } else {
                    22f
                },
                2,
            ),
        )
        val subtitle = if (size == FestivalWidgetSize.Medium) {
            listOf(model.subtitle, model.info).filter { it.isNotBlank() }.joinToString(" · ")
        } else {
            model.subtitle
        }
        setTextViewText(R.id.widget_subtitle, subtitle)
        setTextViewText(R.id.widget_info, model.info)
        setViewVisibility(R.id.widget_info, if (model.info.isEmpty() || size != FestivalWidgetSize.Large) View.GONE else View.VISIBLE)
        setTextViewText(R.id.widget_footer, model.footer)
        listOf(R.id.widget_subtitle, R.id.widget_info).forEach { setTextColor(it, ink) }
        setInt(R.id.widget_footer, "setBackgroundColor", ink)
        setTextColor(R.id.widget_footer, lime)
        setInt(R.id.widget_footer, "setMinimumHeight", dp(if (size == FestivalWidgetSize.Large) 44 else 34))
        removeAllViews(R.id.widget_rows)
        if (size == FestivalWidgetSize.Large) {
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
