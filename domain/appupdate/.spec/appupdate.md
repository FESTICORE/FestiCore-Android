---
spec: appupdate
modules: [domain/appupdate, app]
---

# 앱 업데이트 안내 Spec

> 앱 시작 때 스토어에 새 버전이 있으면 선택 업데이트 안내 팝업을 띄운다.

iOS 대응: `Projects/Domain/AppUpdateDomain/**`, `Projects/App/Sources/Navigation/Splash/SplashFeature.swift`, 문구 `FCAlertState.appUpdate`.

## 동작 규칙

1. 스플래시가 보이면 2초 애니메이션과 새 버전 확인을 함께 시작하고, 둘 다 끝나야 다음 화면으로 넘긴다.
2. 확인은 Play In-App Updates `updateAvailability() == UPDATE_AVAILABLE`일 때만 안내한다. 5초 안에 답이 없거나 실패하면 안내하지 않는다.
3. 팝업: 제목 "새로운 버전이 출시되었어요!", 확인 "지금 업데이트", 취소 "나중에 할게요". Play는 버전 이름을 주지 않아 본문에 버전 숫자를 넣지 않는다.
4. "지금 업데이트"는 Play 스토어 앱 페이지를 열고 다음 화면으로 넘기지 않는다(iOS · Attendance와 같다). "나중에 할게요"와 뒤로 가기는 팝업을 닫고 시작 흐름을 잇는다.
5. 강제 업데이트는 없다.

## 제약 / 가정

- Play에서 설치하지 않은 빌드(로컬 · 내부 APK)는 확인이 실패해 안내하지 않는다.
