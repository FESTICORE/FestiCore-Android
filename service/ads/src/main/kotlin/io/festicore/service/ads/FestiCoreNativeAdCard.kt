package io.festicore.service.ads

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.TextViewCompat
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import io.festicore.ui.designkit.R as DesignKitR
import io.festicore.ui.designkit.tokens.FestiCoreRadius
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import kotlin.math.roundToInt

@Composable
internal fun FestiCoreNativeAdCard(ad: NativeAd) {
    val colors = AdColors(
        background = FestiCoreSemanticColor.backgroundElevated.color.toArgb(),
        media = FestiCoreSemanticColor.fillNormal.color.toArgb(),
        badge = FestiCoreSemanticColor.fillStrong.color.toArgb(),
        title = FestiCoreSemanticColor.labelNormal.color.toArgb(),
        body = FestiCoreSemanticColor.labelAssistive.color.toArgb(),
        advertiser = FestiCoreSemanticColor.labelNeutral.color.toArgb(),
        line = FestiCoreSemanticColor.lineStrong.color.toArgb(),
    )
    AndroidView(
        factory = { NativeAdCardView(it) },
        modifier = Modifier.fillMaxWidth(),
        onRelease = NativeAdCardView::release,
        update = { it.bind(ad, colors) },
    )
}

private data class AdColors(
    val background: Int,
    val media: Int,
    val badge: Int,
    val title: Int,
    val body: Int,
    val advertiser: Int,
    val line: Int,
)

// iOS `FCNativeAdCard.Metric`: 토큰에 없는 고유 크기.
private val HeaderIconSize = 20.dp
private val BadgeHeight = 18.dp
private val AdChoicesInset = 44.dp
private val MediaSize = 120.dp
private val ButtonHeight = 40.dp
private val ButtonBorder = 1.dp

/**
 * iOS `FCNativeAdCard` 구조: 헤더(광고 배지 · 광고주 로고 · 광고주명)와 그 아래 미디어 + 제목 · 본문 · 고정 버튼.
 * iOS의 "i" 정보 버튼 자리는 AdMob이 그리는 AdChoices 아이콘이 맡는다(광고 정책상 숨기거나 따로 만들지 않는다).
 */
private class NativeAdCardView(context: Context) : FrameLayout(context) {
    private val adView = NativeAdView(context)
    private val media = MediaView(context)
    private val headline = adText(FestiCoreTextStyle.baseCalloutBold, 1)
    private val advertiser = adText(FestiCoreTextStyle.baseFootnoteRegular, 1)
    private val body = adText(FestiCoreTextStyle.baseFootnoteRegular, 2)
    private val icon = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
    private val badge = adText(FestiCoreTextStyle.baseCaption2Bold, 1).apply {
        text = "광고"
        gravity = Gravity.CENTER
        setPaddingRelative(px(FestiCoreSpacing.marginM6), 0, px(FestiCoreSpacing.marginM6), 0)
    }
    private val callToAction = adText(FestiCoreTextStyle.baseSubheadlineBold, 1).apply {
        text = DEFAULT_CALL_TO_ACTION
        gravity = Gravity.CENTER
        setPaddingRelative(px(FestiCoreSpacing.paddingP16), 0, px(FestiCoreSpacing.paddingP16), 0)
    }
    private var boundAd: NativeAd? = null

    init {
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val inset = px(FestiCoreSpacing.paddingP16)
            setPadding(inset, inset, inset, inset)
        }
        val header = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPaddingRelative(0, 0, px(AdChoicesInset), 0)
            addView(badge, LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, px(BadgeHeight)))
            addView(
                icon,
                LinearLayout.LayoutParams(px(HeaderIconSize), px(HeaderIconSize)).apply {
                    marginStart = px(FestiCoreSpacing.paddingP8)
                },
            )
            addView(
                advertiser,
                LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = px(FestiCoreSpacing.paddingP8)
                },
            )
        }
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            minimumHeight = px(MediaSize)
            addView(headline, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            addView(
                body,
                LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    topMargin = px(FestiCoreSpacing.paddingP4)
                },
            )
            addView(Space(context), LinearLayout.LayoutParams(0, 0, 1f))
            addView(
                callToAction,
                LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, px(ButtonHeight)).apply {
                    topMargin = px(FestiCoreSpacing.paddingP4)
                },
            )
        }
        val summary = LinearLayout(context).apply {
            addView(media, LinearLayout.LayoutParams(px(MediaSize), px(MediaSize)))
            addView(
                texts,
                LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = px(FestiCoreSpacing.paddingP16)
                },
            )
        }
        column.addView(header, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        column.addView(
            summary,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                topMargin = px(FestiCoreSpacing.paddingP12)
            },
        )
        adView.addView(column, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        media.setImageScaleType(ImageView.ScaleType.CENTER_CROP)
        adView.mediaView = media
        adView.headlineView = headline
        adView.advertiserView = advertiser
        adView.bodyView = body
        adView.iconView = icon
        adView.callToActionView = callToAction
        addView(adView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun bind(ad: NativeAd, colors: AdColors) {
        adView.background = rounded(colors.background, FestiCoreRadius.r16)
        media.background = rounded(colors.media, FestiCoreRadius.r12)
        media.clipToOutline = true
        icon.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(colors.media)
        }
        icon.clipToOutline = true
        badge.background = rounded(colors.badge, FestiCoreRadius.r4)
        badge.setTextColor(colors.title)
        advertiser.setTextColor(colors.advertiser)
        headline.setTextColor(colors.title)
        body.setTextColor(colors.body)
        callToAction.setTextColor(colors.title)
        callToAction.background = rounded(colors.background, FestiCoreRadius.r8).apply { setStroke(px(ButtonBorder), colors.line) }
        if (boundAd === ad) return
        headline.text = ad.headline
        advertiser.bindOptional(ad.advertiser)
        body.bindOptional(ad.body)
        icon.setImageDrawable(ad.icon?.drawable)
        icon.visibility = if (ad.icon == null) View.GONE else View.VISIBLE
        // AdMob 네이티브 정책상 광고가 준 행동 문구를 그대로 쓴다. 없을 때만 iOS 기본 문구 "자세히 보기"를 쓴다.
        callToAction.text = ad.callToAction?.takeIf { it.isNotBlank() } ?: DEFAULT_CALL_TO_ACTION
        media.mediaContent = ad.mediaContent
        adView.setNativeAd(ad)
        boundAd = ad
    }

    fun release() = adView.destroy()

    /** 글꼴 · 크기 · 줄 높이 · 자간을 디자인 토큰에서 가져온다. */
    private fun adText(style: FestiCoreTextStyle, lines: Int) = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, style.size.value)
        TextViewCompat.setLineHeight(
            this,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, style.lineHeight.value, resources.displayMetrics).roundToInt(),
        )
        letterSpacing = style.letterSpacing.value
        includeFontPadding = false
        maxLines = lines
        ellipsize = TextUtils.TruncateAt.END
        typeface = pretendard(style.fontWeight.weight)
    }

    private fun pretendard(weight: Int): Typeface {
        val base = ResourcesCompat.getFont(context, DesignKitR.font.pretendard_variable) ?: Typeface.DEFAULT
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) Typeface.create(base, weight, false) else base
    }

    private fun TextView.bindOptional(value: String?) {
        text = value
        visibility = if (value.isNullOrEmpty()) GONE else VISIBLE
    }

    private fun rounded(color: Int, radius: Dp) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = px(radius).toFloat()
    }

    private fun px(value: Dp) = (value.value * resources.displayMetrics.density).roundToInt()
}

private const val DEFAULT_CALL_TO_ACTION = "자세히 보기"
