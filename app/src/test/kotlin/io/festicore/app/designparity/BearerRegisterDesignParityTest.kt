package io.festicore.app.designparity

import android.app.Application
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.festicore.domain.bearer.entity.BearerClaim
import io.festicore.domain.bearer.entity.BearerFestivalOption
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerFlagStatus
import io.festicore.feature.bearer.board.BearerBoardContent
import io.festicore.feature.bearer.board.BearerBoardCurrent
import io.festicore.feature.bearer.board.BearerBoardState
import io.festicore.feature.bearer.register.BearerRegisterCallbacks
import io.festicore.feature.bearer.register.BearerRegisterContent
import io.festicore.feature.bearer.register.BearerRegisterState
import io.festicore.feature.bearer.register.BearerRegisterUpload
import io.festicore.ui.designkit.theme.FestiCoreTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w393dp-h852dp-mdpi")
class BearerRegisterDesignParityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `업로드 중에는 진행 문구와 비활성 버튼과 취소가 보인다`() {
        var cancels = 0
        val claim = BearerClaim("flg", BearerFlagProfile(id = "flg", name = "호락호락"), isNew = true, coBearerIds = emptyList())
        val festival = BearerFestivalOption(id = "fst", name = "원더리벳 2026", dateText = null, hasPack = false)
        val state = BearerRegisterState(photoData = byteArrayOf(1), upload = BearerRegisterUpload(claim, festival, progress = 0.64))
        composeRule.setContent {
            FestiCoreTheme {
                BearerRegisterContent(state = state, callbacks = BearerRegisterCallbacks(onPhotoCancelTapped = { cancels++ }))
            }
        }
        composeRule.onNodeWithText("사진을 올리고 있어요. 잠시만요").assertExists()
        composeRule.onNodeWithText("사진 올리는 중이에요").assertIsNotEnabled()
        composeRule.onNodeWithText("취소").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, cancels) }
    }

    @Test
    fun `쉬는 중에는 움직이는 파장이 없다`() = assertRipples(BearerFlagLifecycle.Resting, expected = 0)

    @Test
    fun `활동 중에는 파장이 움직인다`() = assertRipples(BearerFlagLifecycle.Active, expected = 1)

    private fun assertRipples(lifecycle: BearerFlagLifecycle, expected: Int) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { FestiCoreTheme { BearerBoardContent(state = board(lifecycle)) } }
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(expected, composeRule.onAllNodesWithTag("BearerRipple", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    private fun board(lifecycle: BearerFlagLifecycle): BearerBoardState {
        val status = BearerFlagStatus("flg", lifecycle, "zone", null, Instant.EPOCH)
        val board = io.festicore.domain.bearer.entity.BearerBoard(BearerFlagProfile(id = "flg", name = "호락호락"), status, 0)
        return BearerBoardState(
            festivalId = "fst",
            flagId = "flg",
            viewerUserId = "usr",
            board = board,
            current = BearerBoardCurrent.of(status),
        )
    }
}
