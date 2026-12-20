---
spec: analytics
modules:
  [
    service/analytics/interface,
    service/analytics/sources,
    app,
    feature/auth,
    feature/festival,
    feature/profile,
    feature/timetable,
    feature/web,
  ]
---

# 분석(Firebase Analytics · Mixpanel · Sentry) Spec

> 설정의 선택적 분석·진단 동의(기본 꺼짐)와 해당 서비스 설정이 있을 때만 수집한다. 기존 화면·버튼·깃발 팔로우·타임테이블·팩 동기화 이벤트 하나를 Firebase Analytics, Mixpanel, Sentry에 전달한다. SDK 실패는 다른 SDK나 앱 기능을 중단하지 않는다.

iOS 대응: `Projects/Service/FestiCoreAnalytics/{Interface/Event,Interface/UseCase,Sources/Configuration,Sources/UseCase}`, 호출처 `App/Sources/{Application/AppDelegate+Configuration.swift:16-18,Navigation/Auth/AuthCoordinator.swift:469-476,Navigation/Account/AccountCoordinator.swift:205,213}` 외 feature 16곳.
설계: `.claude/docs/specs/2026-11-24-ios-structure-alignment-r6-design.md`(4 · 5 · 6.1 · R6b).

**2026-11-25 사용자 결정: Sentry 초기화 추가.** Android 전용 `festicore-android` 프로젝트의 DSN이 유효하면 오류 수집과 20% 성능 추적을 시작한다. DEBUG와 stage flavor는 `stage`, prod release만 `production` 환경으로 보낸다. 개인정보 자동수집 · 스크린샷 · 뷰 계층 · Replay는 끈다. `setUser` · 수동 `user.action` breadcrumb · `user.action.count` · Logs sink를 연결한다. R8 매핑 업로드는 아직 구성하지 않았다. 생명주기 breadcrumb는 유지하지만 사용자 상호작용·시스템 이벤트 자동 breadcrumb는 끈다. 2026-11-28부터 선택적 동의가 있어야 Sentry를 시작한다.

## 동작 규칙

1. 시작 순서(`FestiCoreApplication.onCreate`): `FirebaseConfiguration.configure`(초기 자동 수집 꺼짐) → Koin 시작 → `FestiCoreAnalyticsConfiguration.configure`(저장된 동의 확인 후 SDK별 초기화) → `AnalyticsUseCase.registerBaseProperties()`. iOS는 Koin이 없어 설정 직후 부른다.
2. 토큰(`FESTICORE_MIXPANEL_TOKEN`, 환경 변수 → `local.properties` → 빈 값)은 앞뒤 공백을 지운 값이 비어 있지 않을 때만 쓴다. 비면 `MixpanelAPI.getInstance`를 부르지 않는다. 이후 Mixpanel 호출만 무시한다(iOS `Mixpanel.safeMainInstance() == nil`). Sentry는 유효한 설정과 활성 SDK를 모두 확인한 뒤 독립적으로 호출한다.
3. Mixpanel은 `trackAutomaticEvents = false`로 한 번만 만든다.
4. 공통 슈퍼 프로퍼티: `os_type`(`android`) · `environment`(flavor: `stage` · `production`, 설정 전이면 `unknown`, iOS `FestiCoreEnvironment`) · `app_version`(versionName) · `build`(versionCode). 버전을 읽지 못하면 빈 문자열.
5. `identify(userId, method)`: 빈 ID는 무시. `identify(userId)` → method가 있으면 `people.set("provider", method)` → 슈퍼 프로퍼티 `is_logged_in = true`(+ `login_provider`). Sentry에는 같은 ID와 선택적 `data.login_provider`만 설정하며 Mixpanel 토큰이 없어도 동작한다.
6. `reset()`: Mixpanel `reset()` 후 공통 슈퍼 프로퍼티만 다시 등록한다(`is_logged_in` 없음). Sentry user도 null로 지운다(Mixpanel 토큰 유무와 독립).
   - 세션을 잃으면 사용자를 분리한다. `AppCoordinator`가 현재 사용자를 비우는 모든 경로(`forgetCurrentUser`)에서 reset한다: 로그아웃 · 탈퇴 성공, 계정 작업 중 로그인 잃음, 세션 만료, 재확인 401, 로그인 직후 계정 확인 401(첫 진입 · 로그인 시트). 다른 세션의 오래된 결과로 버리는 경우는 reset하지 않는다.
   - iOS와 다른 점: iOS는 `AccountCoordinator.swift:205,213`에서만 reset하고 `SessionCoordinator.swift:196-224`(세션 만료) · `:341-351`(프로필 401) · `:430-435`(약관 저장 401)에서는 하지 않는다. iOS도 Android도 계정 확인 전에 identify(`AuthCoordinator.swift:469`)하므로, 확인이 401로 끝나면 distinct ID · `is_logged_in`이 남는다. Android는 이것을 남기지 않는다.
7. `track(event)`: 이름 · 속성은 아래 표와 같고, 디버그 로그(`FestiCoreLogger.debug`, sink로 가지 않는 단계)에 이름 · 정렬된 속성 키만 남긴다. Sentry INFO breadcrumb(category=`user.action`)에는 이름과 같은 속성을, `user.action.count`에는 값 1과 `event` 이름 및 문자열 속성만 보낸다(Boolean 제외). 카운트는 iOS `includesSentryInteractionMetric`과 같이 `screen_view`는 주요 화면 10개, `ui_action`은 주요 버튼 30개만 세고 나머지 이벤트는 모두 센다. `screen_view`는 추가로 `navigation` breadcrumb(type · category `navigation`, data `to`=화면 rawValue)를 남긴다(iOS는 UIKit 화면 전환 자동 breadcrumb).
8. 앱 Logs sink는 같은 인스턴스를 한 번만 등록한다. NETWORK는 URL/응답이 포함될 수 있어 제외하고 INFO→INFO, NOTICE→WARN, ERROR→ERROR, FAULT→FATAL로 전달한다. iOS와 같이 원문 메시지 대신 고정 메시지 `app_log`와 속성 `category` · `code.file` · `code.function`(클래스.메서드) · `code.line`(호출 위치를 찾을 때만)만 보낸다. Sentry로 보내는 최저 단계는 Stage INFO, Prod ERROR다(iOS production `.error`). 로그캣 최저 단계는 Stage debug DEBUG, Stage release INFO, Prod NOTICE다. DEBUG/VERBOSE는 외부 sink로 전달하지 않는다. SDK 비활성/설정 없음이면 수동 SDK 호출을 하지 않는다.
9. 설정 → 선택적 분석·진단 → 분석·진단 공유에서 기기별로 켜고 끈다. 처음은 꺼짐이며 로그인/핵심 기능 이용 조건이 아니다. `core/storage`에 Boolean만 영구 저장한다. 허용 저장 실패 시 수집하지 않는다. 철회는 저장 실패에도 현재 프로세스에서 즉시 적용하고 저장 실패를 화면에 알린다(재시작 시 이전 저장값일 수 있음).
10. 철회 시 이벤트/identify를 차단하고 Mixpanel `optOutTracking`, Firebase 수집 중지·동의 거부·분석 데이터 reset, Sentry close를 수행한다. Sentry 오류·트랜잭션·로그 beforeSend도 거부 상태를 검사한다. 이미 서버에 도착한 정보 삭제를 뜻하지 않으며 진행 중 전송 취소까지 보장하지 않는다.
11. Firebase는 기존 기본 FirebaseApp이 있을 때만 사용한다. `google_app_id` 등 필수 리소스는 기존 flavor 설정 네 값이 모두 있을 때 빌드에서 생성하며 추적 소스에 값을 쓰지 않는다. SDK 자동 화면 이벤트는 끄고 기존 `screen_view`의 `screen`만 `screen_name`으로 매핑한다. Boolean 속성은 1/0 Long으로 변환한다. Firebase의 광고 ID 수집 및 광고 저장/사용자 데이터/개인화 동의는 비활성이다. `AD_ID` 권한은 AdMob 광고(UMP 동의 뒤)용으로만 선언한다. 동의 후 SDK 자체 세션·참여 등 자동 이벤트는 발생할 수 있다.
12. Firebase identify는 내부 user ID·로그인 제공자만 연결한다. 로그아웃/탈퇴 reset에서 user ID/제공자를 비우고 `resetAnalyticsData` 후 공통 속성을 다시 등록한다. 수집을 켜기 이전 이벤트와 identify는 재생하지 않으므로 이미 로그인한 사용자가 켜면 다음 로그인까지 익명이다.

| 이벤트            | 이름               | 속성                                                                                                                                                                                                         |
| ----------------- | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `SignUp`          | `sign_up`          | `method`                                                                                                                                                                                                     |
| `ScreenView`      | `screen_view`      | `screen`, `referrer`(있을 때만)                                                                                                                                                                              |
| `UiAction`        | `ui_action`        | `action`, `screen`                                                                                                                                                                                           |
| `FlagFollow`      | `flag_follow`      | `is_following`                                                                                                                                                                                               |
| `TimetableAction` | `timetable_action` | `action`                                                                                                                                                                                                     |
| `PackSync`        | `pack_sync`        | `result`(`updated` · `not_modified` · `failed`)                                                                                                                                                              |
| `FestivalJourney` | `festival_journey` | `action`(`festival_selected` · `search_submitted` · `festival_bookmarked` · `festival_unbookmarked` · `ticket_opened` · `live_board_opened` · `directions_opened` · `prep_guide_opened` · `login_completed`) |
| `CrewAction`      | `crew_action`      | `action`(`created` · `joined` · `left` · `status_changed` · `gather_created` · `gather_responded`), `result`(`success` · `failure`)                                                                          |

### 허용 속성 목록 (개인정보 · 토큰 금지)

- 이벤트 속성 키는 위 표의 6개(`method` · `screen` · `referrer` · `action` · `is_following` · `result`)만 쓴다. 값은 enum 문자열 · Boolean뿐이다. `festival_journey` · `crew_action`에는 축제 · 크루 ID, 크루 이름, 검색어, 초대 코드, 구역, 서버 오류 원문을 넣지 않는다. iOS와 맞추어 flag_id/festival_id/set_id를 Mixpanel과 Sentry 양쪽에서 제외한다. 기존 ID 기반 대시보드에는 더 이상 이 속성이 제공되지 않는다.
- 사용자 ID는 Mixpanel `identify`, Firebase `setUserId`, Sentry user.id로 설정한다. 앱이 만드는 이벤트 속성·로그 메시지에는 넣지 않는다. Sentry SDK는 Logs/metrics에 scope의 사용자 ID 또는 설치 식별자를 자동으로 붙일 수 있다. 이 동작은 iOS와 동일하게 유지하며 사용자 식별 진단 데이터 수집에 포함한다.
- 이메일 · 닉네임 · 프로필 사진 · 토큰 · 인가 코드 · 위치 · URL은 어떤 호출에도 넣지 않는다. 새 속성은 이 목록을 먼저 고치고 리뷰(`REVIEW.md` 항상 확인)에서 본다.

### 호출처 (iOS file:line → Android)

| iOS                                                                    | Android                                                                                                                                      |
| ---------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| `AppDelegate+Configuration.swift:17-18`                                | `FestiCoreApplication.onCreate`                                                                                                              |
| `AuthCoordinator.swift:469-476` identify · sign_up                     | `LaunchLoginViewModel.acceptLogin`(로그인 성공 직후, 계정 확인 전)                                                                           |
| `AccountCoordinator.swift:205,213` reset                               | `AppCoordinator.forgetCurrentUser`(계정 작업 끝 · 세션 만료 · 재확인 401 · 로그인 직후 401, 규칙 6)                                          |
| `LoginFeature.swift:119` ui_action login                               | `LaunchLoginViewModel.onSignInTapped`(바로 로그인 `onSignInRequested`는 남기지 않음, iOS `AuthCoordinator.swift:181`)                        |
| `WebFeature.swift:72`                                                  | `WebViewModel.onAppear`(첫 로드만)                                                                                                           |
| `AccountSettingsFeature.swift:122,130`                                 | `AccountSettingsViewModel.onWithdrawTapped` · `onLogoutTapped`                                                                               |
| `ProfileFeature.swift:226`                                             | `ProfileViewModel.onAppear`                                                                                                                  |
| `FestivalFlagFeature.swift:142`                                        | `FlagViewModel.onAppeared`                                                                                                                   |
| `FestivalFlagDirectory.swift:270`                                      | `FlagViewModel.onFollowResponse` 성공                                                                                                        |
| `FestivalFlagDetailFeature.swift:528`                                  | `FlagDetailViewModel` 팔로우 성공                                                                                                            |
| `FestivalFeature.swift:882,895`                                        | `FestivalListViewModel.onAppear` · `LiveBoardViewModel.onAppear`                                                                             |
| `FestivalFeature.swift:1685,1723`                                      | `FestivalListViewModel.onPackDownloadFinished` · `onPackDownloadFailed`                                                                      |
| `TimetableFeature.swift:355,376,394` · `+Schedule.swift:73`            | `TimetableViewModel.onClockStarted` · `onDaySelected` · `onMineOnlyToggled` · `onScheduleToggled`                                            |
| `AuthCoordinator.swift:479` journey login_completed                    | `LaunchLoginViewModel.acceptLogin`(identify 직후)                                                                                            |
| `FestivalFeature.swift:805` journey festival_selected                  | `FestivalListViewModel.onSelectFestival`(목록에 있을 때) · `LiveBoardViewModel.onSwitcherFestivalChosen`(시트 목록에 있을 때)                |
| `FestivalFeature.swift:856,864` bookmarked · search_submitted          | `FestivalListViewModel.onToggleBookedFestival`(저장 성공 · 같은 사용자) · `onRecentSearchSubmitted`                                          |
| `FestivalFeature.swift:929,1091,1157` live_board · directions · ticket | `LiveBoardViewModel.onAppear` · `onHomeDirectionsTapped`(선택 축제가 있을 때) · `FestivalListViewModel.onTicketLinkTapped`(예매처가 있을 때) |
| `FestivalCoordinator.swift:308` prep_guide_opened                      | `FestivalCoordinator.onPrepRequested`(준비 화면 경로를 실제로 쌓을 때)                                                                       |
| `FestivalCrewCreateFeature.swift:189,193` crew created                 | `CrewCreateViewModel.onCreateSucceeded` · `onCreateFailed`                                                                                   |
| `FestivalCrewJoinFeature.swift:212,240,246` left · joined              | `CrewJoinViewModel.leaveAndJoin`(나감 성공) · `onJoined` · `onJoinFailed`                                                                    |
| `FestivalCrewFeature.swift:576-598,736` status · gather                | `CrewViewModel.updateStatus` · `onGatherResponded` · `onGatherResponseFailed` · `onGathered`                                                 |

### 화면 · 상호작용 계측 (2026-12-02, #250)

- `screen_view`: 화면 컴포저블 첫 줄의 `TrackScreen(AnalyticsScreen.X)`가 한 번만 보낸다(재구성 · 회전 복원에서는 다시 보내지 않는다). 기본값(`LocalAnalyticsUseCase`)은 아무것도 보내지 않아 미리보기 · 테스트가 안전하다. 이미 ViewModel이 보내는 화면(web · profile · festival_list · festival_flag · live_board · timetable)에는 `TrackScreen`을 붙이지 않는다.
- `ui_action`: 사용자가 누르거나 바꾼 곳의 ViewModel `onXxxTapped` 함수 첫 줄에서 `analyticsUseCase.action(AnalyticsButton.X, AnalyticsScreen.Y)`를 부른다. 자유 입력 텍스트 변경 · 생명주기 · 내부 콜백 · 화면이 대신 부른 결과 처리에서는 보내지 않는다. 하단 탭은 `MainTabCoordinator.onTabSelected`(탭 바를 누를 때만, 다른 흐름의 `onTabRequested`는 제외)가 `main_tab`으로 보낸다.
- rawValue는 iOS `AnalyticsScreen` · `AnalyticsButton`과 같다. Android에만 있는 값: 화면 `home_widget_settings`, 버튼 `share` · `open_home_widget`.
- iOS와 같은 버튼 값(2026-12-15): 설정 법률 문서는 문서별 `open_sources` · `open_terms` · `open_privacy` · `open_location_terms`, 보드 알림 `notification_open`, 보드 깃발 찾기 `flag_discovery`, 목록 팩 받기 `download`, 크루 초대 링크 `crew_invite_link`, 깃발 기수 등록 완료의 둘째 버튼 `alternate`, 설정 홈 · 깃발 상세의 차단 목록 열기 `open_blocked_list`.

- iOS와 같은 화면 · 버튼 값(2026-12-20, Mixpanel 플랫폼 합산용): 목록 당겨서 새로고침 `refresh` · 오류 카드 `retry`(`festival_refresh`는 더 쓰지 않음), 최근 검색어 `festivalSearch.select`, 전환 시트 `festivalSwitcher.show_all`, 보드 상단 뒤로 `liveBoard.back` · 공식 소식 `open_notice`, 깃발 목록 당겨서 새로고침 `refresh`, 깃발 상세 뒤로 `back` · 위젯 고정 `change_preference`, 알림함 뒤로 `back` · 선택 모드 행 `select`, 가입 뒤로 `cancel`, 로그인 시트 `cancel`, 준비 안내 `prepGuide`(`select_tag` · `skip` · `next`), 준비물 `prepChecklist`(`select` · `add` · `skip` · `finish`), 기수 등록 · 프로필 존 `select_zone` · 일정 공개 `change_preference`, 존 시트 `select` · `submit`, 일정 고르기 `save`, 타임테이블 변경 배너 `open_notice`, 계정 다시 확인 `retry`, 알림 설정 · 차단 목록 `back` · `retry`(알림 `open_system_settings`).
- iOS에만 있는 화면(`auth_migration` · `auth_retry` · `pinned_flag_picker`)과 잠금화면 설정의 `stop` · `open_pinned_flag`는 Android에 해당 UI가 없어 남기지 않는다.

## 엣지 케이스

- 토큰이 공백뿐이면 토큰 없음과 같다.
- `configure`를 두 번 불러도 Mixpanel은 하나다.
- 계정 작업 중 로그인을 잃은 경우: iOS는 `isLoggedIn == false`면 `sessionExpired`로 가 reset하지 않고, `.notAuthenticated`로 끝나면 reset한다. Android는 `SessionLost` 하나로 합쳐 두 경우 모두 reset한다(규칙 6).
- 날짜 선택은 다른 날을 고르고 축제가 있을 때만, 내 일정 토글은 실제로 넣거나 뺐고 축제가 있을 때만 남긴다(iOS와 같음).

## 제약 / 가정

- Mixpanel · Sentry SDK import는 `service/analytics/sources`에서만(check-boundaries). feature는 `:service:analytics:interface`만 의존할 수 있다(설계 쟁점 F2).
- 토큰은 추적 파일에 두지 않는다. PR CI에는 넣지 않는다. 릴리스 CI 비밀 등록은 사람이 한다.

## 작업 모듈

| 모듈                                                    | 계층    | 변경 내용                                                                        |
| ------------------------------------------------------- | ------- | -------------------------------------------------------------------------------- |
| `service/analytics/interface`                           | service | 이벤트 타입 · `AnalyticsUseCase` · `PreviewAnalyticsUseCase`                     |
| `service/analytics/sources`                             | service | `configuration/` · `usecase/` · `di/serviceAnalyticsModule`                      |
| `service/serviceassembly`                               | service | Koin 목록에 추가                                                                 |
| `app` · `build-logic`                                   | app     | 시작 순서 · `BuildConfig.MIXPANEL_TOKEN` · `BuildConfig.SENTRY_DSN` · 계정 reset |
| `feature/{auth,festival,profile,timetable,web}/sources` | feature | 호출처 이식                                                                      |

## 영향 범위

| 모듈                               | 계층   | 영향 이유                                   |
| ---------------------------------- | ------ | ------------------------------------------- |
| `.claude/scripts/check-boundaries` | 하네스 | SDK 경계 · feature 예외 · sources 조립 규칙 |

## 미해결 질문

- 기존 Stage Firebase 설정과 서비스별 대시보드 접근 권한으로 실제 수신을 검증해야 한다. 로컬 가짜 sink/SDK callback 통과는 수신 증거가 아니다.
- 서버 제공 개인정보 처리방침의 처리자·수집 항목·보유 기간·국외 이전 고지와 제품 동의 문구를 담당자가 일치시켜야 한다. Android 작업에서 백엔드 정책을 수정하거나 게시하지 않는다.

## 로그 수준과 공식 SDK 경계

- Mixpanel `setEnableLogging(false)`, Sentry `isDebug=false`: SDK 원문 로그가 ID·페이로드를 노출하지 않도록 환경과 무관하게 끈다. Stage 진단은 앱의 이벤트 이름·속성 **키**만 사용한다. Sentry diagnosticLevel은 Stage debug INFO/나머지 ERROR로 명시하며 SDK debug 자체는 비활성이다.
- Firebase Android Analytics에는 iOS `setLoggerLevel` 대응 앱 API가 없다. 앱에서 존재하지 않는 API나 전역 시스템 속성을 호출하지 않는다. 개발 기기의 공식 `adb shell setprop debug.firebase.analytics.app io.festicore.co`는 DebugView용이며 로그 수준과 다르다. 공통 앱 ID로 설치된 빌드에 적용되므로 먼저 앱 이름의 Stage 표기를 확인한다. 합성 테스트 계정·Stage Firebase 설정으로만 사용하고 종료 시 `.none.`으로 복구한다. `log.tag.FA`/`FA-SVC` VERBOSE는 원문 데이터 노출 위험 때문에 앱/Release 설정에 넣지 않는다.
- 공식 문서: [Firebase 수집 제어](https://firebase.google.com/docs/analytics/android/configure-data-collection), [Firebase 환경별 리소스](https://firebase.google.com/docs/projects/multiprojects), [DebugView](https://firebase.google.com/docs/analytics/debugview), [Mixpanel Android API](https://mixpanel.github.io/mixpanel-android/com/mixpanel/android/mpmetrics/MixpanelAPI.html), [Sentry Logs](https://docs.sentry.io/platforms/android/logs/).

## Sentry 옵션 (iOS `SentryConfiguration` 대응, 2026-12-15)

- 성능: `tracesSampleRate` 0.2, 프로파일링 `profileSessionSampleRate` 1.0 + `ProfileLifecycle.TRACE`(샘플된 트랜잭션 동안만), Activity 자동 트랜잭션은 SDK 기본값.
- 안정성: ANR(iOS app hang) 기준 2초(`anrTimeoutIntervalMillis` 2000), 세션 추적은 SDK 기본(30초).
- Logs · Metrics를 명시적으로 켠다(iOS `enableLogs` · `enableMetrics`).
- 실행 메트릭: SDK가 시작되면 한 번 `app.launch.count`(1)와 게이지 `app.device.memory_total_mb` · `processor_count` · `thermal_state`(API 29 미만 0) · `low_power_mode`(0/1)를 속성 `environment` · `source=app_launch`만 붙여 보낸다.
- 네트워크: iOS `enableNetworkBreadcrumbs` · `enableCaptureFailedRequests` = false와 같이 HTTP 요청 breadcrumb · 실패 요청 캡처를 하지 않는다(Gradle 플러그인 `tracingInstrumentation` 꺼짐). 앱 NETWORK 로그도 Sentry로 보내지 않는다.
- 오류 capture: iOS와 같이 수동 `captureException` 호출 없이 SDK 자동 크래시 · ANR 수집만 쓴다.
- iOS에 있지만 넣지 않은 것: `live_activity_action`(Android 잠금화면 Live Update에는 사용자가 축제별로 시작 · 중지하는 동작이 없고 설정 자동 시작 토글만 있다), `enableTimeToFullDisplayTracing`(완료 시점 보고 호출이 없어 모든 화면이 시간 초과로 끝난다), `enableUserInteractionTracing`(Compose 계측 미도입, 사용자 상호작용 자동 breadcrumb는 2026-11-25 결정으로 꺼 둔다), `AppRoot` 트레이스 뷰(SDK 호출을 `app`에 둘 수 없어 Activity 자동 트랜잭션으로 대신한다), MetricKit · Swift async 스택(iOS 전용).

## 변경 이력

- 2026-12-15 iOS 대조: `festival_journey` · `crew_action` 이벤트와 호출처, `environment` 슈퍼 프로퍼티, 주요 화면 · 버튼만 세는 Sentry 메트릭, `navigation` breadcrumb, `app_log` 고정 메시지 · 코드 위치 · Prod ERROR 로그, 프로파일링 · Logs · Metrics · 2초 ANR · 실행 메트릭, iOS와 다른 버튼 값 6곳을 맞춘다.

- #239 Firebase Analytics를 기존 이벤트 경계에 추가하고 기기별 선택적 동의·철회, SDK 실패 격리, 환경별 최소 로그와 광고 수집 차단을 적용한다.

- #235 Sentry 사용자 분리 · 동작 breadcrumb/count · NETWORK 제외 Logs sink 연결. 양쪽 SDK 이벤트의 서버 ID 속성을 iOS처럼 제외하고 debug 로그도 값 대신 키만 남긴다.

- #235 Android 전용 `festicore-android` 프로젝트 DSN 초기화와 오류 · 성능 수집 추가. HTTPS · 공개 키 · 호스트 · 숫자 프로젝트 경로를 검증하고 잘못된 DSN은 시작하지 않는다. DEBUG 또는 Stage는 stage, prod release는 production 환경이다.

- #208 세션을 잃는 모든 경로에서 분석 사용자 분리(리뷰 R6-REV-2)
- #208 Mixpanel 분석 모듈과 iOS 호출처 이식(Sentry 제외)
