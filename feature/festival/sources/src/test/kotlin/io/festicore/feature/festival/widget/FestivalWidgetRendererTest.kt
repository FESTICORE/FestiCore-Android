package io.festicore.feature.festival.widget

import android.app.Activity
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import io.festicore.domain.festival.widget.FestivalWidgetPresentation
import io.festicore.domain.festival.widget.WidgetPhase
import io.festicore.domain.festival.widget.presentWidget
import io.festicore.feature.festival.sources.R
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FestivalWidgetRendererTest {
    @Test fun compactSizesKeepTheActionInsideTheWidget() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        for ((size, width) in listOf(FestivalWidgetSize.Small to 150, FestivalWidgetSize.Medium to 280)) {
            val model = FestivalWidgetPresentation(WidgetPhase.Playing, "긴 공연 제목 두 줄까지", "23:30–01:00 공연 시간", info = "긴 무대 이름과 다음 공연 정보")
            val view = createWidgetViews(context, model, size, open).apply(context, FrameLayout(context))
            view.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(150, View.MeasureSpec.EXACTLY),
            )
            view.layout(0, 0, width, 150)
            val footer = view.findViewById<TextView>(R.id.widget_footer)
            assertTrue("$size footer bottom=${footer.bottom}", footer.bottom <= 150 - view.paddingBottom)
            assertTrue("$size action keeps readable height", footer.height >= 34)
        }
    }

    @Test fun `data widget follows the Figma poster header and edge-to-edge bar`() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        assertEquals("NOW PLAYING", widgetEyebrow(WidgetPhase.Playing))
        assertEquals("UP NEXT", widgetEyebrow(WidgetPhase.Before))
        assertEquals("LAST CALL", widgetEyebrow(WidgetPhase.GoingHome))
        assertEquals("SEE YOU", widgetEyebrow(WidgetPhase.Finished))
        assertEquals("NEXT", widgetRowsHeading(WidgetPhase.Playing))
        assertEquals("TODAY · 내 일정", widgetRowsHeading(WidgetPhase.Before))
        val model = FestivalWidgetPresentation(WidgetPhase.Before, "곧 시작해요!", "15:00 개장", rows = listOf("15:30  아티스트 · 메인"))
        for (size in FestivalWidgetSize.entries) {
            val view = createWidgetViews(context, model, size, open).apply(context, FrameLayout(context))
            view.measure(
                View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(if (size == FestivalWidgetSize.Large) 320 else 160, View.MeasureSpec.EXACTLY),
            )
            view.layout(0, 0, 320, if (size == FestivalWidgetSize.Large) 320 else 160)
            val chip = view.findViewById<TextView>(R.id.widget_chip)
            val topLine = view.findViewById<TextView>(R.id.widget_top_line)
            val footer = view.findViewById<TextView>(R.id.widget_footer)
            if (size == FestivalWidgetSize.Small) {
                assertEquals(View.VISIBLE, chip.visibility)
                assertEquals("UP NEXT", chip.text.toString())
                assertEquals(View.GONE, topLine.visibility)
            } else {
                assertEquals(View.GONE, chip.visibility)
                assertEquals("UP NEXT", topLine.text.toString())
            }
            assertEquals(
                size == FestivalWidgetSize.Large,
                view.findViewById<View>(R.id.widget_rows_heading).visibility == View.VISIBLE,
            )
            assertEquals(0, footer.left)
            assertEquals(320, footer.right)
            assertEquals(FestiCoreSemanticColor.staticWhite.light.toArgb(), footer.currentTextColor)
        }
    }

    @Test fun headerBitmapContainsGlyphsWithinBoundedMemory() {
        val context = RuntimeEnvironment.getApplication()
        val bitmap = widgetHeadingBitmap(context, "곧 시작해요! 긴 축제 제목도 안전하게", 300, 22f, 2)
        assertTrue(bitmap.width >= 120)
        assertTrue(bitmap.width <= 512)
        assertTrue(bitmap.height <= 192)
        assertTrue(bitmap.allocationByteCount <= 512 * 192 * 4)
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        assertTrue(pixels.any { android.graphics.Color.alpha(it) > 0 })
    }

    @Test fun `each native size exposes the real content and accessibility without Compose`() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        for (size in FestivalWidgetSize.entries) {
            val model = FestivalWidgetPresentation(WidgetPhase.Playing, "아티스트", "23:30–01:00", rows = listOf("첫 공연", "다음 공연"))
            val view = createWidgetViews(context, model, size, open).apply(context, FrameLayout(context))
            assertTrue(view.contentDescription.toString().contains("아티스트"))
            assertNotNull(view.findViewById<android.widget.ImageView>(R.id.widget_title_image).drawable)
            assertTrue(view.contentDescription.toString().contains("23:30–01:00"))
        }
    }

    @Test fun `native widget uses bundled fonts and clips its rounded background`() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        val view = createWidgetViews(
            context,
            FestivalWidgetPresentation(WidgetPhase.Playing, "아티스트", "23:30–01:00"),
            FestivalWidgetSize.Medium,
            open,
        ).apply(context, FrameLayout(context))
        assertEquals(
            context.resources.getFont(io.festicore.ui.designkit.R.font.pretendard_variable),
            view.findViewById<TextView>(R.id.widget_subtitle).typeface,
        )
        view.measure(
            View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(180, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, 320, 180)
        assertTrue("Widget root must clip its rounded outline", view.clipToOutline)
        val outline = Outline()
        view.outlineProvider.getOutline(view, outline)
        assertTrue("Widget root must have a rounded outline", outline.radius > 0f)
    }

    @Test fun `provider is private and declares home widget metadata`() {
        val context = RuntimeEnvironment.getApplication()
        val component = android.content.ComponentName(context, FestivalWidgetProvider::class.java)
        val info = runCatching {
            context.packageManager.getReceiverInfo(component, android.content.pm.PackageManager.GET_META_DATA)
        }.getOrNull()
        assertNotNull(info)
        assertFalse(info?.exported ?: true)
        assertTrue((info?.metaData?.getInt("android.appwidget.provider") ?: 0) != 0)
    }

    @Test
    @Config(sdk = [30, 35], qualifiers = "xhdpi")
    fun `no pack layout exposes size-specific copy and opens the festival list`() {
        val context = RuntimeEnvironment.getApplication()
        val target = Intent("widget.open.festival.list")
        val open = PendingIntent.getActivity(context, 744, target, PendingIntent.FLAG_IMMUTABLE)
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val actions = listOf("탭해서 페스티벌 고르기", "탭해서 시작하기", "탭하면 페스티벌 목록으로 가요")
        FestivalWidgetSize.entries.zip(actions).forEach { (size, action) ->
            val rendered = renderNoPack(context, size, open)
            val view = rendered.root
            assertEquals(action, view.findViewById<TextView>(R.id.widget_footer).text.toString())
            assertEquals(
                FestiCoreSemanticColor.staticWhite.light.toArgb(),
                view.findViewById<TextView>(R.id.widget_footer).currentTextColor,
            )
            assertEquals(if (size == FestivalWidgetSize.Small) "팩을 받아요" else "페스티벌 고르기", view.contentDescription.toString().split(", ")[1])
            val mediumHint = view.findViewById<ImageView>(R.id.widget_no_pack_hint)
            val largeHint = view.findViewById<TextView>(R.id.widget_subtitle)
            if (size == FestivalWidgetSize.Medium) {
                assertEquals(View.VISIBLE, mediumHint.visibility)
                assertTrue(view.contentDescription.toString().contains("팩을 받으면 여기에 무대가 떠요"))
                assertTrue(mediumHint.drawable is BitmapDrawable)
            } else {
                assertEquals(View.GONE, mediumHint.visibility)
            }
            if (size == FestivalWidgetSize.Large) {
                assertEquals(View.VISIBLE, largeHint.visibility)
                assertTrue(view.contentDescription.toString().contains("오프라인에서도 그대로 보여요."))
                val chevron = view.findViewById<ImageView>(R.id.widget_no_pack_chevron)
                assertEquals(View.VISIBLE, chevron.visibility)
                val pixels = IntArray(chevron.width * chevron.height)
                val arrow = Bitmap.createBitmap(chevron.width, chevron.height, Bitmap.Config.ARGB_8888)
                chevron.draw(Canvas(arrow))
                arrow.getPixels(pixels, 0, chevron.width, 0, 0, chevron.width, chevron.height)
                assertTrue("The chevron is white", pixels.any { it == FestiCoreSemanticColor.staticWhite.light.toArgb() })
            } else {
                assertEquals(View.GONE, largeHint.visibility)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val outline = Outline()
                view.outlineProvider.getOutline(view, outline)
                assertTrue(view.clipToOutline)
                assertTrue(outline.radius > 0f)
            }
            assertEquals(action, view.contentDescription.toString().substringAfterLast(", "))
            activity.setContentView(view)
            val footer = rendered.footer
            assertFalse("The footer uses the labeled root click target", footer.isClickable)
            val time = android.os.SystemClock.uptimeMillis()
            listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP).forEach { actionId ->
                val touch = MotionEvent.obtain(time, time, actionId, footer.width / 2f, footer.top + footer.height / 2f, 0)
                assertTrue(view.dispatchTouchEvent(touch))
                touch.recycle()
            }
            shadowOf(context.mainLooper).idle()
            assertEquals(target.action, shadowOf(context).nextStartedActivity.action)
            assertTrue(view.performClick())
            assertEquals(target.action, shadowOf(context).nextStartedActivity.action)
        }

        val unavailable = createWidgetViews(
            context,
            FestivalWidgetPresentation(WidgetPhase.Unavailable, "위젯을 불러올 수 없어요", "다시 열어주세요"),
            FestivalWidgetSize.Small,
            open,
        ).apply(context, FrameLayout(context))
        assertNull(unavailable.findViewById<View>(R.id.widget_no_pack_footer_bar))
        assertTrue(unavailable.contentDescription.toString().contains("위젯을 불러올 수 없어요"))
    }

    @Test
    @Config(sdk = [30, 35], qualifiers = "xhdpi")
    fun `no pack geometry keeps both compact title lines and the full width action`() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        val medium = renderNoPack(context, FestivalWidgetSize.Medium, open)
        val large = renderNoPack(context, FestivalWidgetSize.Large, open)
        assertTrue("The Large headline is larger than the Medium headline", large.headlineDp > medium.headlineDp)
        FestivalWidgetSize.entries.forEach { size ->
            val baseline = renderNoPack(context, size, open).headlineDp
            for (fontScale in listOf(1f, 1.3f, 2f)) {
                val config = Configuration(context.resources.configuration).apply { this.fontScale = fontScale }
                val configured = context.createConfigurationContext(config)
                val rendered = renderNoPack(configured, size, open)
                assertNoPackGeometry(rendered, size, configured)
                assertTrue("$size at $fontScale×", rendered.headlineDp >= baseline * 0.8f)
            }
        }
    }

    @Test
    @Config(sdk = [35], qualifiers = "xhdpi")
    fun `dense small widgets retain the headline's logical size`() {
        val context = RuntimeEnvironment.getApplication()
        val open = PendingIntent.getActivity(context, 0, Intent(Intent.ACTION_VIEW), PendingIntent.FLAG_IMMUTABLE)
        val size = FestivalWidgetSize.Small
        val baseline = renderNoPack(context, size, open).headlineDp
        for (density in listOf(480, 640)) {
            for (fontScale in listOf(1f, 1.3f, 2f)) {
                val config = Configuration(context.resources.configuration).apply {
                    densityDpi = density
                    this.fontScale = fontScale
                }
                val configured = context.createConfigurationContext(config)
                val rendered = renderNoPack(configured, size, open)
                assertNoPackGeometry(rendered, size, configured)
                assertTrue("$density dpi at $fontScale× height=${rendered.headlineDp}", rendered.headlineDp >= baseline * 0.8f)
            }
        }
    }

    private fun assertNoPackGeometry(
        rendered: NoPackRender,
        size: FestivalWidgetSize,
        context: Context,
    ) {
        val (root, footer, title, bitmap) = rendered
        val density = context.resources.displayMetrics.density
        assertEquals(root.width, footer.width)
        assertEquals(root.height, footer.bottom)
        assertEquals(((if (size == FestivalWidgetSize.Large) 44 else 34) * density).roundToInt(), footer.height)
        assertTrue("$size title bottom=${title.bottom}, footer top=${footer.top}", title.bottom <= footer.top)
        assertTrue(
            "$size at ${context.resources.configuration.fontScale}× / ${context.resources.displayMetrics.densityDpi}dpi " +
                "title slot=${title.height - title.paddingTop}, bitmap drawable=${title.drawable.intrinsicHeight}",
            title.height - title.paddingTop >= title.drawable.intrinsicHeight - 1,
        )
        val decorations = when (size) {
            FestivalWidgetSize.Small -> emptyList()
            FestivalWidgetSize.Medium -> listOf(R.id.widget_no_pack_sparkle, R.id.widget_no_pack_sparkle_small)
            FestivalWidgetSize.Large -> listOf(R.id.widget_no_pack_sparkle_large, R.id.widget_no_pack_sparkle_large_accent)
        }
        decorations.forEach { id ->
            val sparkle = root.findViewById<View>(id)
            val titleBounds = android.graphics.RectF(0f, 0f, title.width.toFloat(), title.height.toFloat())
            title.matrix.mapRect(titleBounds)
            assertTrue("$size title clears sparkle", titleBounds.right + title.left <= sparkle.left + 1)
        }
        if (size == FestivalWidgetSize.Medium) {
            val hint = root.findViewById<ImageView>(R.id.widget_no_pack_hint)
            assertTrue("Medium hint stays above footer", hint.bottom <= footer.top)
        }
        if (size == FestivalWidgetSize.Large) {
            val subtitle = root.findViewById<TextView>(R.id.widget_subtitle)
            val layout = subtitle.layout
            val lastLine = layout.lineCount - 1
            assertTrue("Large hint stays above footer", subtitle.bottom <= footer.top)
            assertTrue("Large hint has room for the last line", layout.getLineBottom(lastLine) <= subtitle.height)
            assertEquals("Large hint has no ellipsis", 0, layout.getEllipsisCount(lastLine))
            assertEquals("Large hint includes all the copy", subtitle.text.length, layout.getLineEnd(lastLine))
        }
        assertTrue(bitmap.width <= 512)
        assertTrue(bitmap.height <= 192)
        val inkRows = (0 until bitmap.height).map { row -> (0 until bitmap.width).any { Color.alpha(bitmap.getPixel(it, row)) > 0 } }
        assertTrue(inkRows.any { it })
        if (size == FestivalWidgetSize.Small) {
            val middle = bitmap.height / 2
            assertTrue("The opening line has ink", inkRows.take(middle).any { it })
            assertTrue("The closing line has ink", inkRows.drop(middle).any { it })
            assertTrue("There is a line break in the middle", inkRows.subList(middle * 3 / 4, middle * 5 / 4).any { !it })
        }
    }

    private fun renderNoPack(
        context: Context,
        size: FestivalWidgetSize,
        open: PendingIntent,
    ): NoPackRender {
        val density = context.resources.displayMetrics.density
        val width = ((if (size == FestivalWidgetSize.Small) 150 else 280) * density).roundToInt()
        val height = ((if (size == FestivalWidgetSize.Large) 280 else 150) * density).roundToInt()
        val view = createWidgetViews(context, presentWidget(null, 0L), size, open).apply(context, FrameLayout(context))
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, width, height)
        val title = view.findViewById<ImageView>(R.id.widget_title_image)
        return NoPackRender(view, view.findViewById(R.id.widget_no_pack_footer_bar), title, (title.drawable as BitmapDrawable).bitmap)
    }

    private data class NoPackRender(
        val root: View,
        val footer: View,
        val title: ImageView,
        val bitmap: Bitmap,
    ) {
        val headlineDp: Float get() = bitmap.height * 160f / bitmap.density
    }
}
