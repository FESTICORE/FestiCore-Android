package io.festicore.feature.festival.flagdetail

import android.os.Build
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

private val HeaderPhotoBlurRadius = 20.dp

@Composable
internal fun flagHeroHeaderBlur(scroll: ScrollState, headerHeight: Int): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return Modifier
    val statusBars = WindowInsets.statusBars
    return Modifier.drawWithCache {
        val strip = obtainGraphicsLayer()
        val radius = HeaderPhotoBlurRadius.toPx()
        val samplingMargin = ceil(radius * 3).toInt()
        strip.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
        onDrawWithContent {
            if (!drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                drawContent()
                return@onDrawWithContent
            }

            // The photo starts below the initial header and moves upward with the scroll.
            val photoOffset = scroll.value - headerHeight
            val photoHeight = size.height.toInt()
            val barTop = (photoOffset + statusBars.getTop(this)).coerceIn(0, photoHeight)
            val barBottom = (photoOffset + headerHeight).coerceIn(0, photoHeight)
            if (barTop >= barBottom) {
                drawContent()
                return@onDrawWithContent
            }

            // Avoid showing the sharp image through a blurred, translucent thumbnail.
            clipRect(top = barTop.toFloat(), bottom = barBottom.toFloat(), clipOp = ClipOp.Difference) {
                this@onDrawWithContent.drawContent()
            }

            val sampleTop = (barTop - samplingMargin).coerceAtLeast(0)
            val sampleBottom = (barBottom + samplingMargin).coerceAtMost(photoHeight)
            strip.record(size = IntSize(size.width.toInt(), sampleBottom - sampleTop)) {
                translate(top = -sampleTop.toFloat()) { this@onDrawWithContent.drawContent() }
            }
            clipRect(top = barTop.toFloat(), bottom = barBottom.toFloat()) {
                translate(top = sampleTop.toFloat()) { drawLayer(strip) }
            }
        }
    }
}
