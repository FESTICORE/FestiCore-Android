package io.festicore.app.navigation.bearer

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.festicore.domain.bearer.bearer.BearerUseCase
import io.festicore.domain.bearer.entity.BearerBoard
import io.festicore.domain.bearer.entity.BearerClaim
import io.festicore.domain.bearer.entity.BearerFestival
import io.festicore.domain.bearer.entity.BearerFlagLifecycle
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerFlagStatus
import io.festicore.domain.bearer.entity.BearerFlagTag
import io.festicore.domain.bearer.entity.BearerProfileChange
import io.festicore.domain.bearer.entity.BearerRegisterRequest
import io.festicore.domain.bearer.testing.FakeBearerUseCase
import io.festicore.domain.festival.catalog.FestivalCatalogUseCase
import io.festicore.domain.festival.entity.FestivalCatalogItem
import io.festicore.domain.festival.entity.FestivalCatalogPage
import io.festicore.domain.festival.entity.FestivalReceivedPack
import io.festicore.domain.festival.receivedpack.FestivalReceivedPackUseCase
import io.festicore.feature.bearer.BearerRoute
import io.festicore.feature.bearer.di.bearerFeatureModule
import io.festicore.service.analytics.usecase.AnalyticsUseCase
import io.festicore.service.analytics.usecase.PreviewAnalyticsUseCase
import io.festicore.ui.designkit.theme.FestiCoreTheme
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w393dp-h852dp-mdpi")
class BearerEntryHostEditTest {
    @get:Rule val composeRule = createComposeRule()
    private val profile = BearerFlagProfile("flag", "호락호락", tags = listOf(BearerFlagTag.Slam))
    private var festivalFails = false
    private var saves = 0
    private var invites = 0
    private var closes = 0
    private var savedChange: BearerProfileChange? = null
    private var response: CompletableDeferred<BearerFlagProfile>? = null
    private var visible by mutableStateOf(true)
    private var catalog = emptyList<FestivalCatalogItem>()

    @Before
    fun setUp() {
        val fake = FakeBearerUseCase(
            onFetchFestival = {
                if (festivalFails) error("팩 조회 실패")
                BearerFestival("festival", "원더리벳 2026", emptyList())
            },
            onFetchBoard = {
                BearerBoard(profile, BearerFlagStatus("flag", BearerFlagLifecycle.Scheduled, null, null, Instant.EPOCH), 0)
            },
            onUpdateProfile = { _, change ->
                savedChange = change
                saves++
                response?.await() ?: profile
            },
            onMakeRegisterRequest = { festivalId, change -> BearerRegisterRequest(festivalId, change, "key") },
            onRegister = { BearerClaim("flag", profile, isNew = true, coBearerIds = emptyList()) },
            onInviteCoBearer = {
                invites++
                error("예상하지 않은 초대")
            },
        )
        startKoin {
            modules(
                bearerFeatureModule,
                module {
                    single<BearerUseCase> { fake }
                    single<AnalyticsUseCase> { PreviewAnalyticsUseCase }
                    single<FestivalReceivedPackUseCase> {
                        object : FestivalReceivedPackUseCase {
                            override suspend fun receivedPacks(): List<FestivalReceivedPack> = emptyList()

                            override suspend fun refreshReceivedPacks(): List<FestivalReceivedPack> = emptyList()
                        }
                    }
                    single<FestivalCatalogUseCase> {
                        object : FestivalCatalogUseCase {
                            override suspend fun cachedFestivals(): List<FestivalCatalogItem> = catalog

                            override suspend fun refreshFestivals(): List<FestivalCatalogItem> = catalog

                            override suspend fun festivalPage(after: String?, limit: Int): FestivalCatalogPage = error("예상하지 않은 목록 조회")

                            override fun imageUrl(value: String?): String? = value
                        }
                    }
                },
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `마이 편집 저장은 완료 화면 없이 호스트를 닫는다`() {
        show()
        composeRule.onNodeWithText("프로필 수정").assertIsDisplayed()
        composeRule.onNodeWithText("저장").performClick()
        composeRule.waitUntil { closes == 1 }
        assertEquals(1, saves)
        composeRule.onNodeWithText("깃발이 준비됐어요").assertDoesNotExist()
    }

    @Test
    fun `팩 조회 실패에도 잠긴 축제 대체 이름을 표시하고 저장한다`() {
        festivalFails = true
        show()
        val tile = composeRule.onNode(hasText("참여 페스티벌") and isSelected())
        tile.assertIsNotEnabled().assertIsSelected()
        composeRule.onNodeWithText("저장").performClick()
        composeRule.waitUntil { closes == 1 }
        assertEquals(1, saves)
    }

    @Test
    fun `계획 선택에서 돌아온 뒤 저장 중에는 새 계획이나 초대를 열지 않는다`() {
        response = CompletableDeferred()
        show()
        composeRule.onNodeWithText("오늘 계획").performScrollTo().performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("오늘 갈 무대를 골라 주세요").isDisplayed() }
        composeRule.onNodeWithText("0개 선택 완료").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("저장").isDisplayed() }
        composeRule.onNodeWithText("저장").performClick()
        composeRule.waitUntil { saves == 1 }
        assertEquals(emptyList<String>(), savedChange?.plan)
        composeRule.onNodeWithText("오늘 계획").performScrollTo().performClick()
        composeRule.onNodeWithText("공동 기수 초대").performScrollTo().performClick()
        composeRule.onNodeWithText("오늘 갈 무대를 골라 주세요").assertDoesNotExist()
        assertEquals(0, invites)
        composeRule.runOnIdle { response?.complete(profile) }
        composeRule.waitUntil { closes == 1 }
        assertEquals(1, saves)
    }

    @Test
    fun `일반 등록 경로는 저장 뒤 완료 화면을 표시한다`() {
        show(editMode = false)
        composeRule.onNodeWithText("저장하기").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("깃발이 준비됐어요").isDisplayed() }
        composeRule.onNodeWithText("깃발이 준비됐어요").assertIsDisplayed()
        assertEquals(1, saves)
        assertEquals(0, closes)
    }

    @Test
    fun `기수 여부에서 시작한 등록은 완료 화면에서 흐름을 닫는다`() {
        catalog = listOf(FestivalCatalogItem(id = "festival", name = "원더리벳", firstDate = "2099-01-01", lastDate = null, packVersion = 1))
        composeRule.setContent {
            FestiCoreTheme {
                if (visible) {
                    BearerEntryHost(
                        startRoute = BearerRoute.RoleChoice,
                        viewerUserId = "viewer",
                        onRegistered = {},
                        onPackRequested = {},
                        onClose = {
                            closes++
                            visible = false
                        },
                    )
                }
            }
        }
        composeRule.onNodeWithText("기수예요").performClick()
        composeRule.onNodeWithText("다음").performClick()
        composeRule.waitUntil { composeRule.onAllNodes(hasText("원더리벳", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText("원더리벳 · 1/1").performScrollTo().performClick()
        composeRule.onNodeWithText("예) 호락호락").performTextInput("호락호락")
        composeRule.onNodeWithText("등록하고 기수 시작하기").performClick()
        composeRule.waitUntil { composeRule.onAllNodes(hasText("나중에 받을게요")).fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText("나중에 받을게요").performClick()
        composeRule.waitUntil { closes == 1 }
    }

    private fun show(editMode: Boolean = true) {
        composeRule.setContent {
            FestiCoreTheme {
                if (visible) {
                    BearerEntryHost(
                        startRoute = BearerRoute.Profile("festival", "flag", isEditMode = editMode),
                        viewerUserId = "viewer",
                        onRegistered = {},
                        onPackRequested = {},
                        onClose = {
                            closes++
                            visible = false
                        },
                    )
                }
            }
        }
        composeRule.waitUntil {
            composeRule.onAllNodes(hasText(if (editMode) "저장" else "저장하기")).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
