package io.festicore.feature.profile.settings

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import io.festicore.domain.festival.moderation.FestivalBlockedEntry
import io.festicore.domain.festival.moderation.FestivalBlockedList
import io.festicore.ui.designkit.theme.FestiCoreTheme
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * iOS `BlockedListView`는 빈 안내 · 이름 · 아래 안내 글자에 `festiCoreLineBox`를 둔다(Figma S17 F · H).
 * Robolectric은 실제 글꼴이 없어 높이 대신 그린 글자의 줄 상자 스타일이 토큰 줄 상자 스타일과 같은지 본다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BlockedListDesignParityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `빈 차단 목록 제목과 안내는 줄 상자를 쓴다`() {
        show(BlockedListState(list = FestivalBlockedList(emptyList(), emptyList())))

        assertLineBox("차단한 깃발이나 크루원이 없어요", FestiCoreTextStyle.baseHeadlineBold)
        assertLineBox("차단하면 여기에서 다시 풀 수 있어요", FestiCoreTextStyle.baseFootnoteRegular)
    }

    @Test
    fun `차단 목록 이름과 아래 안내는 줄 상자를 쓴다`() {
        show(
            BlockedListState(
                list = FestivalBlockedList(flags = emptyList(), crewMembers = listOf(FestivalBlockedEntry.CrewMember("1", "민지"))),
            ),
        )

        assertLineBox("민지", FestiCoreTextStyle.baseCalloutBold)
        assertLineBox("차단을 풀면 다시 보여요. 끊긴 팔로우는 직접 다시 눌러야 해요.", FestiCoreTextStyle.baseFootnoteRegular)
    }

    private fun show(state: BlockedListState) {
        composeRule.setContent { FestiCoreTheme { BlockedListContent(state = state) } }
    }

    private fun assertLineBox(text: String, token: FestiCoreTextStyle) {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        val style = results.first().layoutInput.style
        val expected = token.textStyle
        assertEquals(expected.lineHeight, style.lineHeight)
        assertEquals(expected.lineHeightStyle, style.lineHeightStyle)
    }
}
