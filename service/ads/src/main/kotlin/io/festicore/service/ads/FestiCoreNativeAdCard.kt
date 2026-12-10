package io.festicore.service.ads

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import kotlin.math.roundToInt

@Composable
internal fun FestiCoreNativeAdCard(ad: NativeAd) {
    val colors = AdColors(
        background = FestiCoreSemanticColor.backgroundElevated.color.toArgb(),
        media = FestiCoreSemanticColor.fillNormal.color.toArgb(),
        badge = FestiCoreSemanticColor.fillStrong.color.toArgb(),
        title = FestiCoreSemanticColor.labelNormal.color.toArgb(),
        body = FestiCoreSemanticColor.labelNeutral.color.toArgb(),
        auxiliary = FestiCoreSemanticColor.labelAssistive.color.toArgb(),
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
    val auxiliary: Int,
    val line: Int,
)

private class NativeAdCardView(context: Context) : FrameLayout(context) {
    private val adView = NativeAdView(context)
    private val media = MediaView(context)
    private val headline = adText(16f, 2, bold = true)
    private val advertiser = adText(12f, 1)
    private val body = adText(13f, 2)
    private val badge = adText(11f, 1, bold = true).apply {
        text = "광고"
        setPadding(dp(5), dp(2), dp(5), dp(2))
    }
    private val callToAction = adText(14f, 1, bold = true).apply {
        gravity = Gravity.CENTER
        minimumHeight = dp(40)
    }
    private var boundAd: NativeAd? = null

    init {
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val summary = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(media, LinearLayout.LayoutParams(dp(120), dp(120)))
        }
        val metadata = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPaddingRelative(dp(12), 0, 0, 0)
        }
        val attribution = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPaddingRelative(0, 0, dp(44), 0)
            addView(badge)
            addView(
                advertiser,
                LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(6)
                },
            )
        }
        metadata.addView(attribution)
        metadata.addView(
            headline,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(4)
            },
        )
        metadata.addView(
            body,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(4)
            },
        )
        summary.addView(metadata, LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        column.addView(summary, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        column.addView(
            callToAction,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(12)
            },
        )
        adView.addView(column, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        adView.mediaView = media
        adView.headlineView = headline
        adView.advertiserView = advertiser
        adView.bodyView = body
        adView.callToActionView = callToAction
        addView(adView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun bind(ad: NativeAd, colors: AdColors) {
        adView.background = rounded(colors.background, 16)
        media.background = rounded(colors.media, 8)
        media.clipToOutline = true
        badge.background = rounded(colors.badge, 4)
        badge.setTextColor(colors.title)
        advertiser.setTextColor(colors.auxiliary)
        headline.setTextColor(colors.title)
        body.setTextColor(colors.body)
        callToAction.setTextColor(colors.title)
        callToAction.background = rounded(colors.background, 8).apply { setStroke(dp(1), colors.line) }
        if (boundAd === ad) return
        headline.text = ad.headline
        advertiser.bindOptional(ad.advertiser)
        body.bindOptional(ad.body)
        callToAction.bindOptional(ad.callToAction)
        media.mediaContent = ad.mediaContent
        adView.setNativeAd(ad)
        boundAd = ad
    }

    fun release() = adView.destroy()

    private fun adText(
        size: Float,
        lines: Int,
        bold: Boolean = false,
    ) = TextView(context).apply {
        textSize = size
        maxLines = lines
        ellipsize = TextUtils.TruncateAt.END
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun TextView.bindOptional(value: String?) {
        text = value
        visibility = if (value.isNullOrEmpty()) GONE else VISIBLE
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()
}
