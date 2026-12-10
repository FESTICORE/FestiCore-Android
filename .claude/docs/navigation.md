# 화면 전환 (Navigation 3 · 기능별 Coordinator)

iOS TCAFlow와 같이 **기능마다 Coordinator 하나가 화면 스택(routes)을 State로 갖고**, 자식 화면은 "무슨 일이 일어났는지"만 알린다.
어디로 이동할지는 Coordinator가 정한다. 화면끼리 서로를 직접 열지 않는다.

| 개념 | iOS (TCAFlow) | Android (Navigation 3 + Orbit) |
|------|---------------|--------------------------------|
| 기능 흐름 담당 | `@FlowCoordinator` `{기능}Coordinator` | `{기능}Coordinator` (Orbit `ContainerHost`) |
| 화면 스택 | `State.routes: [Route<{기능}Screen.State>]` | `CoordinatorState.routes: List<NavKey>` |
| 화면 목록 | `@Reducer enum {기능}Screen` | `@Serializable sealed interface {기능}Route : NavKey` |
| 이동 | `routes.push` · `presentSheet` · `presentCover` · `goBack` · `goBackToRoot` | Coordinator `push` · `goBack` · `goBackToRoot` (+ 필요할 때만 Android `replaceCurrent`) |
| 자식 → 부모 | `delegate` Action | 화면 SideEffect → Coordinator 함수 호출 |
| 그리기 | TCAFlow 뷰 | `NavDisplay(backStack = state.routes, ...)` |
| 다른 기능으로 | 부모 Coordinator로 `delegate` | 부모 Coordinator로 콜백 |


## Android: Navigation 3 + Orbit Coordinator

참고: Android 공식 문서 Navigation 3 (`developer.android.com/guide/navigation/navigation-3`).
Navigation 3는 백스택을 앱이 소유하는 리스트로 다룬다. TCAFlow의 `routes`와 같은 개념이다.
버전은 도입 PR에서 최신 안정판을 확인해 `libs.versions.toml`에 고정한다.

### 경로 (feature `interface`)

```kotlin
// feature/auth/interface/.../AuthRoute.kt
@Serializable
sealed interface AuthRoute : NavKey {
    @Serializable data object Login : AuthRoute
    @Serializable data class SignUp(val inviteCode: String? = null) : AuthRoute
}
```

- 경로는 `interface` 모듈에 둔다. 다른 기능이 이 기능 화면으로 들어올 때 이 타입만 쓴다.
- 경로에 넘기는 값은 id 같은 작은 값만 둔다. 큰 객체는 UseCase로 다시 조회한다.

### Coordinator (feature `sources`)

```kotlin
// feature/auth/sources/.../AuthCoordinator.kt
data class AuthCoordinatorState(val routes: List<NavKey> = listOf(AuthRoute.Login))

sealed interface AuthCoordinatorSideEffect {
    data object Finished : AuthCoordinatorSideEffect   // 부모 Coordinator에 알림 (iOS delegate)
}

class AuthCoordinator : OrbitContainerHost<AuthCoordinatorState, AuthCoordinatorState, AuthCoordinatorSideEffect>, ViewModel() {
    override val container = orbitContainer<AuthCoordinatorState, AuthCoordinatorSideEffect>(AuthCoordinatorState())

    fun push(route: AuthRoute) = intent { reduce { state.copy(routes = state.routes + route) } }
    fun goBack() = intent { reduce { state.copy(routes = state.routes.dropLast(1).ifEmpty { state.routes }) } }
    fun goBackToRoot() = intent { reduce { state.copy(routes = state.routes.take(1)) } }
    fun replaceCurrent(route: AuthRoute) = intent { reduce { state.copy(routes = state.routes.dropLast(1) + route) } }

    // 자식 화면 이벤트 → 이동 결정 (iOS handleRouterAction과 같은 자리)
    fun onSignUpRequested() = push(AuthRoute.SignUp())
    fun onLoggedIn() = intent { postSideEffect(AuthCoordinatorSideEffect.Finished) }
}
```

### 그리기

```kotlin
@Composable
fun AuthFlow(coordinator: AuthCoordinator = koinViewModel(), onFinished: () -> Unit) {
    val state by coordinator.collectAsState()
    coordinator.collectSideEffect { if (it == AuthCoordinatorSideEffect.Finished) onFinished() }

    NavDisplay(
        backStack = state.routes,
        onBack = coordinator::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),   // 화면마다 ViewModel 범위를 나눈다
        ),
        entryProvider = entryProvider {
            entry<AuthRoute.Login> {
                LoginScreen(
                    onSignUpRequested = coordinator::onSignUpRequested,
                    onLoggedIn = coordinator::onLoggedIn,
                )
            }
            entry<AuthRoute.SignUp> { key -> SignUpScreen(inviteCode = key.inviteCode, onDone = coordinator::goBack) }
        },
    )
}
```

- 화면(`LoginScreen`)은 자기 ViewModel의 SideEffect를 받아 콜백(`onSignUpRequested`)만 부른다. 백스택을 직접 바꾸지 않는다.
- `rememberViewModelStoreNavEntryDecorator()`를 반드시 넣는다. 없으면 화면 ViewModel이 Activity 범위로 공유된다.
- Coordinator 이동 함수 이름은 iOS TCAFlow와 같게 둔다(`push` · `goBack` · `goBackToRoot`). `replaceCurrent`는 iOS에 없어 Android만 쓴다(iOS는 `goBack()` + `push`).

## 앱 단위 흐름

- iOS `AppCoordinator`처럼 `app`의 루트 Coordinator가 기능 흐름(스플래시 → 온보딩 → `AuthFlow` → 메인 탭)을 전환한다.
- 기능 밖으로 나가는 이동은 항상 부모 Coordinator가 정한다.
- 메인 탭 선택은 `app` `MainTabCoordinator`(iOS 같은 이름, `selectedTab`)가 가진다. `MainTabScreen`은 선택을 인자로 받는 껍데기다.
- 탭 흐름 Coordinator(깃발 `FlagCoordinator` · 마이 `ProfileCoordinator` · 타임테이블 `TimetableCoordinator`, 타임테이블은 화면 `TimetableViewModel`도)는 탭 밖(`AppFlow` 메인 탭 범위)에서 소유해 탭을 바꿔도 스택을 유지한다. 탭 바 숨김은 흐름이 콜백으로 알린다(라이브 · 타임테이블 `onHidesTabBarChanged(Boolean)`, 마이 `(hides, reservesSpace)` — 팝업으로만 숨기면 보이지 않는 탭 바로 자리를 남긴다).
- 탭 흐름의 스택 항목도 탭 밖에서 만든다(iOS `TabView`처럼 탭을 바꿔도 각 탭 화면 ViewModel · `rememberSaveable` 상태 유지, 이슈 #200). 흐름마다 `remember{기능}FlowEntries(...)`가 `rememberDecoratedNavEntries(state.routes, 데코레이터, entryProvider)`를 부르고, `HomeWithCovers`가 네 탭 모두 항상 부른다. 흐름(`{기능}Flow(entries = …)`)은 고른 탭에서만 `NavDisplay(entries = …)`로 그린다. 공식 문서: `rememberDecoratedNavEntries`는 백스택 하나에 하나씩 두고, NavDisplay 밖에서 데코레이터 상태를 유지하려면 이 API를 쓴다. `NavDisplay(backStack, entryDecorators)`를 탭 안에 두면 탭을 바꿀 때 데코레이터가 composition에서 빠지며 화면 ViewModel을 정리한다.
  - 스택에서 빠진 항목(계정 변경 정리 등)은 탭이 안 보여도 바로 정리된다. 다시 열면 새로 만든다.
  - 상태 동기화 효과(계정 · 세션 · 축제 선택 · 존 이름 · 목록 포그라운드)는 `remember{기능}FlowEntries`에, 딥링크 요청 값(`liveRequest` 등)은 `HomeWithCovers`에 두어 숨은 탭에도 바로 닿게 한다. `{기능}Flow`에는 탭이 보일 때 할 일(탭 바 숨김 알림 · 탭 선택 때 다시 읽기 · 화면 SideEffect 받기)만 둔다.
  - 숨은 탭 화면은 composition에서 빠지므로 `onAppear`/`onDisappear`(폴링 · 시계 멈춤)는 그대로 돈다. 라이브 보드 · 존 지도 포그라운드 관찰(`ForegroundEffect`)은 화면이 빠져도 ViewModel 수명 동안 붙어 있어, 숨은 탭에서 앱이 배경으로 가도 팩 감시 · 폴링이 멈춘다(iOS 숨은 탭도 `scenePhase`를 받음).
- 탭 규칙(CIRQLE과 같음): 고른 탭을 다시 누르면 `MainTabCoordinator`가 `BackToRoot(tab)` SideEffect를 보내고 `HomeWithCovers`가 그 탭 흐름의 `goBackToRoot`를 부른다(깃발 목록 · 마이 첫 화면 · 타임테이블, 라이브는 탭 바가 보이는 첫 화면인 라이브 보드까지, 보드가 없으면 목록). 첫 탭(`MainTabCoordinator.FIRST_TAB` = 라이브)이 아닌 탭의 첫 화면에서 시스템 뒤로 가기는 `onBackAtTabRoot`로 첫 탭으로 간다. 이 `BackHandler`는 흐름 `FCNavDisplay`의 `onSettledChange`가 전환 완료를 알린 뒤에만 받고 덮개 · 로그인 시트가 떠 있으면 꺼진다. 첫 탭 첫 화면은 처리하지 않아 시스템이 앱 밖으로 나간다(루트 `AppFlow`는 한 화면 스택이고 `onBack = {}`).
- 한 탭 흐름이 다른 탭 화면을 열 때는 `MainTabCoordinator`가 탭을 고르고 요청 값(`liveRequest` · `flagRequest` · `packDirectionsRequest`)을 두며, 그 흐름이 받아 처리한 뒤 비운다(예: 라이브 보드 "가는 길" → 마이 팩 상세). 라이브 보드 ↔ 타임테이블은 요청 값 대신 domain 공유 상태(`FestivalBoardSelectionUseCase`: 선택 · `requestRetry`)와 저장 이벤트(`FestivalScheduleUseCase.savedSchedules`)로 주고받는다.

## 탭 흐름 FCNavDisplay

탭 흐름(라이브 · 깃발 · 마이 · 타임테이블)은 `NavDisplay` 대신 `ui/sharedui` `io.festicore.ui.sharedui.navigation.FCNavDisplay(entries, onBack, modifier, onSettledChange)`로 그린다. 기능 sources와 app이 모두 쓰는 공용 UI라 `ui/sharedui`에 둔다.

- 스택 항목은 지금처럼 탭 밖에서 `remember{기능}FlowEntries`(`rememberDecoratedNavEntries`)로 만들어 넘긴다. 래퍼는 항목을 감싸 각 화면의 lifecycle만 기록하므로 탭 상태 보존(#200)은 그대로다.
- 뒤로 가기 게이트(`NavBackGate`): 전환 중 연속 뒤로 가기는 하나로 모아 맨 위 화면이 `RESUMED`(Navigation 3에서 전환 끝)가 된 뒤 `onBack`을 한 번만 부른다. 스택이 바뀌면 새 게이트를 만든다. 보낸 `onBack`이 스택을 바꾸지 않으면(이동 차단 등) 전환 시간(350ms)에 여유를 더한 `REOPEN_DELAY_MILLIS` 뒤 게이트를 다시 열어 뒤로 가기가 영영 막히지 않게 한다. 상황에 따라 뒤로 가기를 무시하는 흐름은 게이트 앞에서 `BackHandler`로 받는다(라이브 `prepNavigationBlocked`). 한계: 전환 중에 예측 뒤로 가기를 끝까지 당기면 스택은 전환이 끝난 뒤 줄어 화면이 한 번 튈 수 있다(Navigation 3 `onBack`이 제스처 완료 뒤 불림).
- 전환: `FCNavTransitions` push · pop · predictivePop. 스택이 줄었는데 Navigation 3가 일반 전환으로 분류하면(앞부분이 바뀐 축소) 뒤로 가는 방향을 쓴다.
- `onSettledChange`: 스택이 바뀌면 `false`, 맨 위 화면이 도착하면 `true`. 메인 탭의 탭 첫 화면 뒤로 가기가 쓴다.
- 루트 `AppFlow`(메타데이터로 출발 · 도착 화면을 고르는 `LaunchTransitions.root`)와 로그인 · 가입(`AuthTransitions`), 기수(`BearerEntryHost`, 화면마다 자기 `BackHandler`)는 쓰지 않는다.

## 딥링크

iOS 4단 그대로 둔다(규칙: `core/utility/.spec/deeplink.md`).

1. 파싱: `core/utility` `FestiCoreDeeplink` · `FestiCoreDeeplinkParser`(스킴 `festicore`).
2. 대기: `core/storage` `PendingDeeplinkStore`(최신 하나, 꺼내면 비움).
3. 브리지: `app` `AppDeeplinkBridge`. `MainActivity`(`launchMode="singleTop"`)의 `onCreate` · `onNewIntent` `ACTION_VIEW` 인텐트를 받아 대기에 넣고 신호를 보낸다.
4. 라우팅: `AppCoordinator`가 홈이고 덮개가 없을 때만 꺼내 `OpenDeeplink` SideEffect로 보낸다. 홈 진입 · 덮개 닫힘 때 다시 꺼낸다. `MainTabCoordinator.open`이 탭을 고르고 라이브 경로는 `FestivalCoordinator.onDeeplinkFestival(List)Opened` · `onCrewInviteOpened`로, 깃발 경로는 `FlagCoordinator.openDetail`로 넘긴다. 공연 경로(`Set`)는 푸시(P0)에서 잇고 지금은 로그만 남긴다.

## 화면 전환 애니메이션

iOS 전환 값을 그대로 옮긴다. 값은 상수로 두고 단위 테스트한다(`app/.../navigation/splash/LaunchTransitions.kt`, `feature/auth/sources/.../AuthTransitions.kt`, `ui/sharedui/.../navigation/FCNavTransitions.kt`). 탭 안 스택(라이브 · 깃발 · 마이 · 타임테이블)은 iOS 시스템 push라 같은 값(350ms `FastOutSlowInEasing`, 오른쪽에서 들어오고 아래 화면 1/3 이동, 예측 뒤로도 pop과 같은 값)을 `FCNavDisplay`가 함께 쓴다.

- 곡선: SwiftUI `easeInOut` → Compose `EaseInOut`(`CubicBezierEasing(0.42, 0, 0.58, 1)`), `spring(response:dampingFraction:)` → `spring(dampingRatio = dampingFraction, stiffness = (2π / response)²)`(질량 1 근사, `blendDuration`은 대응 없음). `move(edge:)` → `slideIn/OutHorizontally { ±it }`, `opacity` → `fadeIn/fadeOut`.
- SwiftUI는 들어오는 화면의 등장 전환과 나가는 화면의 퇴장 전환을 따로 쓴다. 루트 `transitionSpec`도 엔트리 `metadata`로 두 화면을 알아 각각 고른다.
- Navigation 3(1.2.1 `NavDisplay`)는 새 스택이 이전 스택의 앞부분이고 더 짧을 때만 pop으로 본다. 맨 앞이 바뀌거나 같은 길이로 바꿔 끼우면 `transitionSpec`을 쓰고 새 화면을 위에(zIndex +1) 그린다. pop은 `popTransitionSpec`, 제스처 중에는 `predictivePopTransitionSpec`을 쓰고 나가는 화면을 위에 그린다.
- 화면 위에 쌓는 화면은 `replaceCurrent` 대신 `push` · `goBack`으로 두어 아래 화면 상태를 유지하고 시스템 뒤로 · predictive back이 pop 전환을 따르게 한다. 화면이 자기 `BackHandler`를 두면 `NavDisplay`의 predictive back이 가려지므로, 스택 첫 화면일 때만 켠다.

## 테스트

- `orbit-test`로 Coordinator 함수 호출 → `routes` State와 `Finished` SideEffect를 검증한다.
- 게이트 · 전환은 `ui/sharedui` `NavBackGateTest` · `FCNavTransitionsTest` · `FCNavDisplayTest`(Robolectric Compose, 전환 중 연타), 탭 상태 보존은 `app` `TabStateRetentionTest`, 탭 규칙은 `MainTabCoordinatorTest`가 본다.
- 딥링크 수동 확인: `adb shell am start -W -a android.intent.action.VIEW -d "festicore://festival/<축제 ID>" io.festiCore.co.stage`(stage 빌드 기준, 앱 꺼짐 · 켜짐 각각).

## 금지

- 화면(Feature · Screen)에서 다른 화면을 직접 열기 금지. Coordinator를 거친다.
- Navigation Compose 2(`NavHost` · `NavController`)와 Navigation 3 섞어 쓰기 금지.
- 경로(`NavKey`)를 `sources`에 두기 금지. 다른 기능이 볼 수 있게 `interface`에 둔다.
