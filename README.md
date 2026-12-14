# FestiCore Android

축제 목록, 공연 시간표와 현장 정보를 한곳에서 확인하는 FestiCore의 Android 앱입니다.
## 사람이 준비할 값과 할 일

비밀 값은 저장소에 넣지 않는다. 로컬은 `local.properties`(추적 안 함), CI는 GitHub Actions 비밀(환경 변수)로 넣는다. 환경 변수가 있으면 먼저 쓰고 없으면 local.properties를 읽는다. 값이 없으면 빌드는 되고 해당 기능만 꺼진다(`build-logic/src/main/kotlin/festicore.android.application.gradle.kts`의 `secretValue`).

### 키 · 값

| 이름                                                                          | 쓰는 곳                                                                     | 없을 때                                            |
| ----------------------------------------------------------------------------- | --------------------------------------------------------------------------- | -------------------------------------------------- |
| `FESTICORE_FIREBASE_STAGE_API_KEY` · `_APP_ID` · `_PROJECT_ID` · `_SENDER_ID` | `service/config` Firebase 초기화(stage)                                     | Firebase를 켜지 않음(로그 한 줄)                   |
| `FESTICORE_FIREBASE_PROD_API_KEY` · `_APP_ID` · `_PROJECT_ID` · `_SENDER_ID`  | 같은 것(prod)                                                               | 같음                                               |
| `FESTICORE_MIXPANEL_TOKEN`                                                    | `service/analytics` Mixpanel(stage · prod 같은 이름)                        | Mixpanel을 만들지 않고 아무것도 보내지 않음        |
| `FESTICORE_SENTRY_DSN` | `service/analytics` 오류 · 성능 수집 | 유효한 HTTPS DSN이 없으면 시작하지 않음 |
| `FESTICORE_GOOGLE_ROUTES_API_KEY`                                             | `core/location` 라이브 보드 귀가 카드 도보 · 자동차 시간(Google Routes API) | 직선거리로 도보 시간만 어림, 자동차 시간은 안 보임 |

`local.properties` 예시(값은 직접 채운다):

```properties
FESTICORE_FIREBASE_STAGE_API_KEY=
FESTICORE_FIREBASE_STAGE_APP_ID=
FESTICORE_FIREBASE_STAGE_PROJECT_ID=
FESTICORE_FIREBASE_STAGE_SENDER_ID=
FESTICORE_FIREBASE_PROD_API_KEY=
FESTICORE_FIREBASE_PROD_APP_ID=
FESTICORE_FIREBASE_PROD_PROJECT_ID=
FESTICORE_FIREBASE_PROD_SENDER_ID=
FESTICORE_SENTRY_DSN=
FESTICORE_MIXPANEL_TOKEN=
FESTICORE_GOOGLE_ROUTES_API_KEY=
```

### 계정 · 콘솔 작업

- **Firebase**: Stage/Prod별 등록과 패키지 일치 여부를 확인한다. 설정 네 값이 모두 있을 때만 초기화한다. 푸시(P0) 수신 구현은 아직 별도 작업이다.
- **Google Cloud Routes API**: API 사용 설정 · 결제 계정 등록 · Google Maps Platform 약관 동의 · 키 발급(Android 앱 제한: 패키지 이름 + 서명 SHA-1).
- **푸시 서버(P0)**: 백엔드 Railway develop · production에 `FCM_SERVICE_ACCOUNT_JSON` 등록, 백엔드 main 승격(사람만).
- **Play Console 데이터 보안 · 개인정보처리방침**: 위치(귀가 카드, Google Routes API로 좌표 전송 — 제3자 제공), 분석(Mixpanel, 이벤트 · 사용자 ID), 오류 · 진단 · 성능(Sentry, Logs/metrics에 사용자 ID 또는 설치 식별자가 자동 첨부될 수 있음).
- **Sentry**: `FESTICORE_SENTRY_DSN`으로 초기화한다. 비거나 잘못된 HTTPS DSN이면 시작하지 않는다. DEBUG는 `stage`, prod release는 `production`으로 구분한다. 사용자 식별·로그아웃 초기화, `user.action` breadcrumb와 `user.action.count`, 앱 로그를 iOS와 같은 방식으로 연결한다. NETWORK 로그와 분석 이벤트의 서버 ID는 보내지 않는다. 앱 로그는 iOS처럼 원문 대신 고정 메시지와 분류 · 코드 위치만, Stage는 INFO 이상, Prod는 ERROR 이상을 전달한다. R8 매핑 업로드는 아직 구성하지 않아 난독화 릴리스의 원본 스택 복원은 미검증이다.

### Firebase · Sentry 설정

앱 ID는 Prod `io.festiCore.co`(Play Console 패키지 이름, 대소문자 포함), Stage `io.festiCore.co.stage`다. Firebase는 환경별 프로젝트에 해당 패키지 이름을 Android 앱으로 등록하고 그 설정을 주입한다. Google OAuth Android 클라이언트와 Routes 키 제한에도 패키지 이름과 서명 SHA-1을 등록한다.

Stage는 `.stage` 접미사로 앱 ID가 달라 같은 기기에 Prod와 함께 설치된다.

`FESTICORE_SENTRY_DSN`은 환경 변수 또는 추적하지 않는 `local.properties`에 완전한 `https://public-key@host/project-id` 형식으로 넣는다. Android 전용 `festicore-android` 프로젝트를 사용하며 디버그 이벤트는 `stage`로 구분한다. iOS 프로젝트의 DSN과 혼용하지 않는다. 크래시 로그 · 기기 진단 · 성능 추적을 Sentry로 전송하므로 Play Console 데이터 보안 신고에도 반영해야 한다. 개인정보 자동수집은 끄며 SDK 설정만으로 오류 메시지 속 개인정보까지 제거되지는 않는다.

런타임 Sentry DSN과 Mixpanel 토큰은 심볼 업로드용 `SENTRY_AUTH_TOKEN`과 별개이며, 업로드 토큰을 APK에 넣지 않는다.

### Play Console 배포

release 빌드는 업로드 키 값 네 개(`FESTICORE_UPLOAD_STORE_FILE` · `_STORE_PASSWORD` · `_KEY_ALIAS` · `_KEY_PASSWORD`)가 모두 있을 때만 서명한다. 키 파일은 저장소 밖(`~/.festicore/festicore-upload.jks`)에 두고, 비밀번호는 `local.properties`와 CI 비밀에만 둔다. 키와 비밀번호는 별도 안전한 곳(비밀번호 관리자)에도 백업한다.

로컬 빌드: `./gradlew :app:bundleProdRelease -Pfesticore.versionCode=N` → `app/build/outputs/bundle/prodRelease/app-prod-release.aab`

사람이 할 일(순서대로):

1. Play Console 앱 `io.festiCore.co`(이미 있음)를 쓴다. 패키지 이름은 대소문자까지 applicationId와 같아야 한다.
2. Play App Signing을 사용하고, 첫 AAB를 내부 테스트 트랙에 직접 올린다. 이때 올린 키가 업로드 키로 등록된다.
3. 앱 콘텐츠: 개인정보처리방침 URL(`https://festicore.up.railway.app/api/v1/legal/privacy`), 데이터 보안(위 "계정 · 콘솔 작업"의 위치 · 분석 · 진단 항목, 그리고 기기 ID · 광고 데이터를 광고 · 추적 목적으로 수집 · 공유), 광고 ID 선언(사용함 · 광고), 광고 포함 여부(AdMob), 콘텐츠 등급, 대상 연령을 입력한다.
4. 스토어 등록정보: 앱 이름 · 짧은 설명 · 자세한 설명은 `fastlane/metadata/android/ko-KR`의 문구(iOS App Store 문구와 같음)를 넣고, 아이콘 512px, 그래픽 이미지 1024×500, 휴대전화 스크린샷 2장 이상을 넣는다.
5. Play 앱 서명 키의 SHA-1을 Google OAuth Android 클라이언트와 Routes API 키 제한에 추가한다(업로드 키 SHA-1과 다르다).
6. Google Cloud 서비스 계정을 만들어 Play Console 사용자로 초대하고 JSON 키를 CI 비밀 `PLAY_SERVICE_ACCOUNT_JSON`에 넣는다.
7. CI 비밀 `FESTICORE_UPLOAD_KEYSTORE_BASE64`(`base64 -i ~/.festicore/festicore-upload.jks`) · `FESTICORE_UPLOAD_STORE_PASSWORD` · `FESTICORE_UPLOAD_KEY_ALIAS` · `FESTICORE_UPLOAD_KEY_PASSWORD`와 prod 설정 값을 등록한다.

이후 배포는 iOS처럼 fastlane으로 한다. 업로드는 기본 초안(draft)으로 올라가고 검토 제출 · 출시는 Play Console에서 사람이 승인한다(`status:completed`면 바로 제출, 앱이 '임시' 상태면 draft만 된다). 빌드 번호를 주지 않으면 Play 트랙의 가장 큰 빌드 번호 + 1을 쓴다. 출시 노트는 `fastlane/release_notes.py`가 앱 버전으로 `fastlane/release_notes.yml`에서 골라 `changelogs/<빌드 번호>.txt`로 붙인다.

```bash
bundle exec fastlane android closed                  # 비공개 테스트(alpha)
bundle exec fastlane android open                    # 공개 테스트(beta)
bundle exec fastlane android deploy track:internal   # 내부 테스트
bundle exec fastlane android metadata                # 등록정보 문구
```

- 로컬: 서명은 `local.properties`의 업로드 키 4개(`FESTICORE_UPLOAD_*`)를 그대로 읽는다. 서비스 계정은 환경 변수 `PLAY_SERVICE_ACCOUNT_JSON_PATH`에 저장소 밖 JSON 키 파일 경로를 준다.
- CI: Actions `Play 릴리스` 워크플로(트랙 internal · alpha · beta, 상태 draft · completed). 비밀 `PLAY_SERVICE_ACCOUNT_JSON`과 업로드 키 비밀이 필요하다.

서비스 계정(`PLAY_SERVICE_ACCOUNT_JSON`) 준비: Google Cloud에서 서비스 계정과 JSON 키를 만들고 Google Play Android Developer API를 켠다 → Play Console 사용자 및 권한에서 서비스 계정 이메일을 초대하고 이 앱에 "출시 관리"(테스트 트랙 출시 · 앱 정보 수정) 권한을 준다 → JSON 본문을 GitHub 비밀 `PLAY_SERVICE_ACCOUNT_JSON`에 넣는다. 키 파일은 저장소에 두지 않는다.
