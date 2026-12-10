---
spec: live-update
modules: [service/liveupdate, core/storage, domain/festival, feature/profile, app]
---

# 잠금화면 Live Update Spec (1단계, 앱 단독)

iOS 대응: `Projects/UI/FestiCoreLiveActivity`, `Projects/Widget/FestiCoreWidget/Extension/FestiCoreFestivalActivityWidget.swift`, `Projects/Feature/Profile/Sources/LockScreen`, `docs/live-activity.md`. Android에서 다른 점만 적는다. 이슈 #276.

## 표시

- Android 16(API 36) 이상은 승격 ongoing 알림(Live Update)으로 잠금화면 상단 · 상태바 칩에 뜬다. 승격 조건: ongoing, contentTitle, BigTextStyle, RemoteViews 없음, colorized 아님, 그룹 요약 아님, `setRequestPromotedOngoing(true)`(API 36 이상에서만 부른다), 매니페스트 `POST_PROMOTED_NOTIFICATIONS`.
- API 26~35는 같은 내용의 일반 ongoing 알림이다(칩 · 잠금화면 상단 고정 없음). 사용자가 시스템 설정에서 승격을 끄면 API 36에서도 일반 알림이다.
- 채널 `festicore_live_update`(IMPORTANCE_DEFAULT, 소리 · 진동 없음, `setOnlyAlertOnce`). 푸시 채널 `festicore_default`와 분리한다.
- 문구는 홈 위젯과 같은 상태 계산(`domain/festival` `presentWidget`)에서 만든다(`decideLiveUpdate`).

| 상태 | 제목(iOS 헤드라인) | 본문 | 칩 |
| --- | --- | --- | --- |
| 개장 2시간 전 ~ 개장 | `15:00 개장` | `곧 시작해요!` · `첫 내 일정 · 아티스트 · 무대 17:00` | 내 일정 카운트다운, 없으면 `예정` |
| 공연 중 | 지금 공연 아티스트 | `16:00–17:00 · 무대` · `다음 내 일정 · …` · 깃발 · 크루 | 내 일정 카운트다운, 없으면 `진행` |
| 공연 사이 | `다음 공연 준비 중` | 다음 공연 | 같음 |
| 마지막 종료 1시간 전 | `귀가 준비!` | `21:00 공연 종료 · 셔틀 · 막차` | 카운트다운, 없으면 `귀가` |
| 종료 시각 미정 | `공연 종료 시각 미정` | 위젯 문구 | `진행` |

- 다음 내 일정 남은 시간은 `setWhen` + `setUsesChronometer` + `setChronometerCountDown`으로 시스템이 그린다. 12시간보다 먼 일정은 세지 않는다.
- 헤더 subText는 축제 이름(iOS eyebrow). 누르면 축제 딥링크를 연다.
- 라임 · Bagel 커스텀 디자인과 Dynamic Island는 옮기지 않는다(RemoteViews 금지).

## 시작 · 갱신 · 종료

- 시작은 사용자가 마이 > 설정 > 잠금화면의 `당일 자동 시작`을 켠 경우뿐이다. 기본값은 꺼짐(iOS는 켬, 정책 위험 때문에 다르게 둔다). 알림 권한이 꺼져 있으면 켤 수 없고 시스템 알림 설정으로 안내한다.
- 켜져 있으면 개장 2시간 전부터 그날 마지막 공연이 끝날 때까지 올린다. 그날이 끝나거나(`DayOver`) 팩이 없거나 지금 공연 · 2시간 안의 공연이 없으면 내린다.
- 앱이 살아 있으면 위젯과 같은 `FestivalWidgetUseCase.changes`와 설정 변경을 구독해 한 잠금 안에서 갱신한다.
- 앱이 꺼져 있으면 WorkManager가 다음 경계(공연 시작 · 종료, 개장 2시간 전 · 개장, 마지막 종료 1시간 전)에 한 번, 그리고 켜져 있는 동안 1시간 주기로 깨워 갱신한다. 정확하지 않아 몇 분 늦을 수 있다. 포그라운드 서비스 · 정확 알람 · 부팅 수신은 쓰지 않는다.
- 사용자가 알림을 지우면(`setDeleteIntent`) `축제 ID@서울 날짜`를 저장하고 그날은 다시 올리지 않는다. 설정을 다시 켜면 기록을 지운다.
- 설정을 끄면 알림과 예약 작업을 모두 지운다.

## 하지 않는 것 (2단계 이후)

- 서버 FCM data 갱신 · 원격 시작(백엔드 별도 이슈), 라이브 보드 켜기 버튼, 잠금화면 깃발 선택, 활동 목록 · 모두 끄기.

## 검증

- 단위: `LiveUpdateContentTest`(상태별 문구 · 종료 사유 · 다음 경계), `LiveUpdateControllerTest`(시작 · 갱신 · 종료 · 지움), `LiveUpdateSettingsStoreTest`, `LockScreenSettingsViewModelTest`.
- Robolectric: `LiveUpdateNotificationTest`(채널 · ongoing · 승격 요청 · 크로노미터 · 칩 문구, API 36과 35).
- 실기기 미확인: 실제 승격(`FLAG_PROMOTED_ONGOING`) · 상태바 칩 · 잠금화면 표시 · `hasPromotableCharacteristics()`(Robolectric에서는 시스템 플래그 때문에 false), WorkManager 지연 폭.
