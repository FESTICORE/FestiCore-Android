package io.festicore.app.navigation.bearer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.festicore.domain.bearer.entity.BearerFlagProfile
import io.festicore.domain.bearer.entity.BearerSet
import io.festicore.feature.bearer.BearerRoute
import io.festicore.feature.bearer.board.BearerBoardScreen
import io.festicore.feature.bearer.claim.BearerClaimScreen
import io.festicore.feature.bearer.claim.BearerClaimViewModel
import io.festicore.feature.bearer.plan.BearerPlanPickScreen
import io.festicore.feature.bearer.plan.BearerPlanPickViewModel
import io.festicore.feature.bearer.profile.BearerProfileScreen
import io.festicore.feature.bearer.profile.BearerProfileViewModel
import io.festicore.feature.bearer.register.BearerRegisterScreen
import io.festicore.feature.bearer.register.BearerRegisterViewModel
import io.festicore.feature.bearer.register.BearerRoleChoiceScreen
import io.festicore.feature.bearer.register.BearerRoleChoiceViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** 앱이 소유하는 기수 여부 · 등록 · 인증 · 프로필 · 보드 경로. */
@Composable
fun BearerEntryHost(
    startRoute: BearerRoute,
    roleChoicePreferredFestivalId: String? = null,
    viewerUserId: String?,
    onRegistered: (festivalId: String) -> Unit,
    onPackRequested: (festivalId: String) -> Unit,
    onClose: () -> Unit,
    /** 프로필 수정에서 깃발을 지웠다. */
    onFlagDeleted: () -> Unit = onClose,
) {
    val routes = remember(startRoute) { mutableStateListOf<NavKey>(startRoute) }
    var claimedProfile by remember(startRoute) { mutableStateOf<BearerFlagProfile?>(null) }
    var planSets by remember(startRoute) { mutableStateOf(emptyList<BearerSet>()) }
    var initialPlan by remember(startRoute) { mutableStateOf(emptyList<String>()) }
    var selectedPlan by remember(startRoute) { mutableStateOf<List<String>?>(null) }

    fun push(next: BearerRoute) {
        routes.add(next)
    }

    fun closeOrPop() {
        if (routes.size > 1) routes.removeAt(routes.lastIndex) else onClose()
    }

    val entries =
        androidx.navigation3.runtime.rememberDecoratedNavEntries(
            backStack = routes,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<BearerRoute.Register> { route ->
                        val viewModel: BearerRegisterViewModel = koinViewModel { parametersOf(route.preferredFestivalId) }
                        LaunchedEffect(viewModel, selectedPlan) {
                            selectedPlan?.let { plan ->
                                viewModel.onPlanChanged(plan)
                                selectedPlan = null
                            }
                        }
                        BearerRegisterScreen(
                            viewModel = viewModel,
                            // 업로드 · 완료 화면(S14 E)은 등록 화면이 보여 주므로 여기서는 핀만 한다(iOS와 같음).
                            onRegistered = { _, festivalId -> onRegistered(festivalId) },
                            onPlanRequested = { festivalId ->
                                val current = viewModel.container.stateFlow.value
                                planSets = current.planSets
                                initialPlan = current.form.plan
                                push(BearerRoute.PlanPick(festivalId))
                            },
                            onPackRequested = onPackRequested,
                            // 저장 완료 화면의 완료는 기수 여부(S14 C)에서 열었어도 흐름을 닫는다(iOS `BearerEntryCoordinator`).
                            onFinished = { onClose() },
                            onClaimRequested = { push(BearerRoute.Claim(it)) },
                            onBackRequested = ::closeOrPop,
                            onCloseRequested = onClose,
                        )
                    }

                    entry<BearerRoute.Claim> { route ->
                        val viewModel: BearerClaimViewModel = koinViewModel { parametersOf(route.festivalId) }
                        BearerClaimScreen(
                            viewModel = viewModel,
                            onClaimed = { festivalId, claim ->
                                claimedProfile = claim.profile
                                push(BearerRoute.Profile(festivalId, claim.flagId, claim.isNew))
                            },
                            onCloseRequested = ::closeOrPop,
                        )
                    }

                    entry<BearerRoute.Profile> { route ->
                        val viewModel: BearerProfileViewModel =
                            koinViewModel {
                                parametersOf(route.festivalId, route.flagId, claimedProfile, route.isNewBearer, route.isEditMode)
                            }
                        LaunchedEffect(viewModel, selectedPlan) {
                            selectedPlan?.let { plan ->
                                viewModel.onPlanChanged(plan)
                                selectedPlan = null
                            }
                        }
                        BearerProfileScreen(
                            viewModel = viewModel,
                            onFinished = { flagId ->
                                routes.clear()
                                routes.add(BearerRoute.Board(route.festivalId, flagId))
                            },
                            onPlanRequested = { festivalId ->
                                val current = viewModel.container.stateFlow.value
                                planSets = current.sets
                                initialPlan = current.plan
                                push(BearerRoute.PlanPick(festivalId))
                            },
                            onCloseRequested = { if (route.isEditMode) onClose() else closeOrPop() },
                            onFlagDeleted = onFlagDeleted,
                        )
                    }

                    entry<BearerRoute.PlanPick> { route ->
                        val viewModel: BearerPlanPickViewModel = koinViewModel { parametersOf(planSets, initialPlan) }
                        BearerPlanPickScreen(
                            viewModel = viewModel,
                            onPicked = { setIds ->
                                selectedPlan = setIds
                                closeOrPop()
                            },
                            onCloseRequested = ::closeOrPop,
                        )
                    }

                    entry<BearerRoute.Board> { route ->
                        BearerBoardScreen(route = route, viewerUserId = viewerUserId, onClose = ::closeOrPop)
                    }

                    entry<BearerRoute.RoleChoice> {
                        val viewModel: BearerRoleChoiceViewModel = koinViewModel()
                        BearerRoleChoiceScreen(
                            viewModel = viewModel,
                            onAudienceChosen = onClose,
                            onBearerChosen = { push(BearerRoute.Register(roleChoicePreferredFestivalId)) },
                            onCloseRequested = onClose,
                        )
                    }
                },
        )

    NavDisplay(
        entries = entries,
        onBack = ::closeOrPop,
    )
}
