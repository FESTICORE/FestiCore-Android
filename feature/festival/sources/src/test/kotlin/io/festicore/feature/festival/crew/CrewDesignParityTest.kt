package io.festicore.feature.festival.crew

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import io.festicore.domain.festival.entity.FestivalCrewInvite
import io.festicore.ui.designkit.theme.FestiCoreTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** iOS `FestivalCrewView.memberModerationSheet`(Figma S16 E · G)와 `FestivalCrewJoinView` 아래 바(S08)를 고정한다. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CrewDesignParityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `크루원 메뉴는 신고하기 목록 줄과 차단하기 줄 그리고 안내를 보인다`() {
        var blockTapped = false
        showMemberMenu(member(isLeader = false), onBlockTapped = { blockTapped = true })

        composeRule.onNodeWithText("민지").assertExists()
        composeRule.onNodeWithText("신고하기").assertExists()
        composeRule.onNodeWithText("신고와 차단은 상대에게 알려지지 않아요.").assertExists()
        composeRule.onNodeWithText("차단하기").performClick()
        composeRule.runOnIdle { assertEquals(true, blockTapped) }
    }

    @Test
    fun `크루장 메뉴는 차단하기 줄이 없고 차단 불가 안내를 보인다`() {
        showMemberMenu(member(isLeader = true))

        composeRule.onNodeWithText("민지 · 크루장").assertExists()
        composeRule.onAllNodesWithText("차단하기").assertCountEquals(0)
        composeRule.onNodeWithText("크루장은 차단할 수 없어요. 신고는 상대에게 알려지지 않아요.").assertExists()
    }

    @Test
    fun `참여할 수 없는 초대의 닫기 버튼은 화면 아래에서 8 떨어진다`() {
        composeRule.setContent {
            FestiCoreTheme {
                CrewJoinContent(
                    state = CrewJoinState(code = "code", hasSession = true, invite = invite(), load = CrewJoinLoad.Loaded),
                    now = NOW,
                )
            }
        }

        val rootBottom = composeRule.onRoot().getBoundsInRoot().bottom
        val buttonBottom = composeRule.onNode(hasText("닫기") and hasClickAction()).getBoundsInRoot().bottom
        assertEquals(8f, (rootBottom - buttonBottom).value, 0.5f)
    }

    private fun showMemberMenu(member: CrewPresentation.Member, onBlockTapped: () -> Unit = {}) {
        composeRule.setContent {
            FestiCoreTheme {
                CrewModerationOverlay(
                    destination = CrewDestination.Moderation.MemberMenu(member),
                    onBlockTapped = onBlockTapped,
                )
            }
        }
    }

    private fun member(isLeader: Boolean) = CrewPresentation.Member(
        id = "user-b",
        nickname = "민지",
        zone = null,
        status = null,
        time = null,
        isMe = false,
        isLeader = isLeader,
        isInactive = false,
    )

    /** 만료된 초대(Figma S08 B): 닫기 하나만 둔다. */
    private fun invite() = FestivalCrewInvite(
        code = "code",
        crewName = "락린이들",
        festivalId = "fst",
        festivalName = "원더리벳 2026",
        inviterNickname = "로이",
        memberCount = 4,
        expiresAt = NOW.minusSeconds(60),
    )

    private companion object {
        val NOW: Instant = Instant.parse("2026-11-07T12:00:00Z")
    }
}
