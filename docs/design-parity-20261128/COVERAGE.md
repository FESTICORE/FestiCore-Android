# 전체 .fig 프레임 대응표

> .fig 직접 분석 후속: [261프레임 속성·상태 증거표](FIG-PROPERTIES.md). 원시 속성 추출과 실제 화면 대조 완료를 구분합니다.

> 추가 후속: [큰 글꼴·S01 상태·실제 시트 호스트 검증](RESUME.md). 기존 전체 픽셀 대조 미완료 경계는 유지합니다.

> 11/28 후속: [로컬 잔여 검증·캡처](LOCAL-GAPS.md), [최종 분석 수집표](ANALYTICS-COLLECTION.md)를 추가했다. 아래 초기 검증 경계 중 긴 콘텐츠/큰 글꼴/회전/위젯 호스트와 GA 미연동 상태는 후속 보고서가 갱신한다. 기존 PNG 24개(프레임 21개)를 찾았으나 최신 전체 native raster는 확보하지 못했다. 전체 픽셀 일치 판정은 여전히 미완료다.


복사본 Design Sxx FRAME 230개를 전부 열거한다. 원본은 204개이며 신규 26개를 표시한다. 이 표의 모듈 대응은 픽셀 일치 판정이 아니다. 프리뷰 캡처는 앱 탐색·API 계약 검증을 대체하지 않는다.

| ID | 화면/상태 | 원본 대비 | Android 경로 | 검증 경계 |
|---|---|---|---|---|
| 82:3880 | S00 페스티벌 목록 - 전체 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 110:427 | S00 페스티벌 목록 - 전체_북마크 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 110:585 | S00 페스티벌 목록 - 예매 완료 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 117:549 | S00 검색 - 최근 검색어 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 117:622 | S00 검색 - 결과 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 117:664 | S00 검색 - 결과 없음 | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:656 | S00 페스티벌 목록 - 전체 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:669 | S00 페스티벌 목록 - 전체_북마크 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:683 | S00 페스티벌 목록 - 예매 완료 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:696 | S00 검색 - 최근 검색어 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:714 | S00 검색 - 결과 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 121:721 | S00 검색 - 결과 없음 (Dark) | 기존 | `festival/festivallist` | 실제 목록·검색 빈 결과 캡처, 예매/북마크 개별 상태 미검증; native Figma raster 없음 |
| 123:6386 | S15 - 2. 깃발 | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 123:6586 | S15 - 3. 준비물 | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 123:7268 | S14-2 가입 정보 (닉네임, 약관 동의) | 기존 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 130:1060 | S15 - 1. 내 일정 고르기 | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 136:1129 | S15 - 1. 내 일정 고르기 (Dark) | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 147:1447 | S14 로그인 시트 | 기존 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 156:1579 | S15 - 2. 깃발 (Dark) | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 156:1704 | S15 - 3. 준비물 (Dark) | 기존 | `festival/prepguide` | 실제 기기 fixture 내 일정/깃발/준비물 라이트·다크 확보; 저장·오류 복구 미검증; native Figma raster 없음 |
| 156:1810 | S14 로그인 시트 (Dark) | 기존 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 156:2003 | S14-2 가입 정보 (닉네임, 약관 동의) (Dark) | 기존 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 161:1972 | S01 - A. 기본 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:2451 | S01 - A2. 기수 계정 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:2511 | S01 - B. 시작 전 (개장·첫 공연 안내) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:2777 | S01 - C. 로그아웃 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:2901 | S01 - D. 빈 상태 (크루·팔로우 없음) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:3038 | S01 - E. 종료 1시간 전 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:3122 | S01 - F. 종료 후 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:3379 | S01 - G. 오프라인 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 166:3516 | S01 - H. 깃발 기능 꺼짐 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 169:3744 | S01 - C-1. 로그아웃 · 크루 로그인 시트 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 169:3810 | S01 - C-2. 로그아웃 · 팔로우 로그인 시트 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 169:3876 | S01-1 알림함 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 173:4176 | S01-1 알림함 · 선택 삭제 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 173:4269 | S01 - A3. 새 알림 (배지 · 상단 배너) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 173:4342 | S01 - D-1. 깃발 안내 숨기기 확인 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:4636 | S01 - A. 기본 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:4937 | S01 - A2. 기수 계정 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:5243 | S01 - B. 시작 전 (개장·첫 공연 안내) (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:5499 | S01 - C. 로그아웃 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:5669 | S01 - D. 빈 상태 (크루·팔로우 없음) (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:5850 | S01 - E. 종료 1시간 전 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:6165 | S01 - F. 종료 후 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:6384 | S01 - G. 오프라인 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:6689 | S01 - H. 깃발 기능 꺼짐 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:6860 | S01 - C-1. 로그아웃 · 크루 로그인 시트 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:7067 | S01 - C-2. 로그아웃 · 팔로우 로그인 시트 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:7274 | S01-1 알림함 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:7360 | S01-1 알림함 · 선택 삭제 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:7455 | S01 - A3. 새 알림 (배지 · 상단 배너) (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 174:7766 | S01 - D-1. 깃발 안내 숨기기 확인 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 188:11870 | S02 - A. 기본 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:7591 | S02 - B. 내 일정만 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:7711 | S02 - C. 시간표 변경 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:7873 | S02 - D. 일정 겹침 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:8002 | S02 - E. 시간표 공개 전 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:8118 | S02 - F. 무대 3개 (가로 스크롤) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 196:8252 | S02 - G. 오프라인 | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8025 | S02 - A. 기본 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8169 | S02 - B. 내 일정만 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8313 | S02 - C. 시간표 변경 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8472 | S02 - D. 일정 겹침 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8617 | S02 - E. 시간표 공개 전 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8701 | S02 - F. 무대 3개 (가로 스크롤) (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 215:8861 | S02 - G. 오프라인 (Dark) | 기존 | `timetable/main` | 프리뷰, 전체 일정/내 일정 저장 서버 연계 미검증; native Figma raster 없음 |
| 220:12289 | S03 - A. 기본 (내 일정 아님) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12383 | S03 - B. 내 일정에 넣음 (토스트) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12574 | S03 - C. 일정 겹침 | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12679 | S03 - D. 시간 변경 | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12779 | S03 - E. 메모 없음 (공연 중) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12873 | S03 - F. 끝난 공연 | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 220:12967 | S03 - G. 라이브 보드에서 열림 | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:9692 | S03 - A. 기본 (내 일정 아님) (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:9871 | S03 - B. 내 일정에 넣음 (토스트) (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:10059 | S03 - C. 일정 겹침 (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:10247 | S03 - D. 시간 변경 (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:10445 | S03 - E. 메모 없음 (공연 중) (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:10622 | S03 - F. 끝난 공연 (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 222:10801 | S03 - G. 라이브 보드에서 열림 (Dark) | 기존 | `ui/sharedui/sheet/SetSheet` | 실제 기기 fixture 6상태 × 라이트/다크 확보; API·실제 탐색·전체 override 미검증; native Figma raster 없음 |
| 226:10724 | S04 - A. 기본 | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 226:11025 | S04 - B. 성향 필터 (슬램) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 226:11181 | S04 - C. 로그아웃 · 팔로우 로그인 시트 | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 226:11816 | S04 - E. 오프라인 (프로필만) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 226:12118 | S04 - F. 오늘 종료 (공연 끝난 뒤) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 229:15286 | S04 - A-1. 정렬 메뉴 열림 | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:12008 | S04 - A. 기본 (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:12265 | S04 - B. 성향 필터 (슬램) (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:12409 | S04 - C. 로그아웃 · 팔로우 로그인 시트 (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:12703 | S04 - E. 오프라인 (프로필만) (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:12910 | S04 - F. 오늘 종료 (공연 끝난 뒤) (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 230:13167 | S04 - A-1. 정렬 메뉴 열림 (Dark) | 기존 | `festival/flag` | 프리뷰, 로그인·팔로우 영속성 미검증; native Figma raster 없음 |
| 264:13581 | S05 - A. 기본 (팔로우 전) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:13689 | S05 - B. 팔로잉 · 잠금화면 표시 켜짐 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:13805 | S05 - C. 오래된 위치 (32분 전) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:13916 | S05 - D. 오늘 계획 비공개 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:13989 | S05 - E. 신고 사유 선택 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:14097 | S05 - F. 쉬는 중 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:14207 | S05 - G. 오늘 종료 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:14308 | S05 - H. 오프라인 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 264:14420 | S05 - I. 로그인 필요 (팔로우 탭) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 266:14156 | S05 - A→B. 팔로우 직후 · 토스트 | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 267:14265 | S05 - A-스크롤. 사진이 Top Bar 아래로 (글래스) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14298 | S05 - A. 기본 (팔로우 전) (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14315 | S05 - A-스크롤. 사진이 Top Bar 아래로 (글래스) (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14332 | S05 - A→B. 팔로우 직후 · 토스트 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14350 | S05 - B. 팔로잉 · 잠금화면 표시 켜짐 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14369 | S05 - C. 오래된 위치 (32분 전) (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14386 | S05 - D. 오늘 계획 비공개 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14399 | S05 - E. 신고 사유 선택 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14418 | S05 - F. 쉬는 중 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14435 | S05 - G. 오늘 종료 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14452 | S05 - H. 오프라인 (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 268:14470 | S05 - I. 로그인 필요 (팔로우 탭) (Dark) | 기존 | `festival/flagdetail` | 프리뷰, 신고/대표/팔로우 쓰기 미실행; native Figma raster 없음 |
| 291:15323 | S09 - A. 기본 (활동 중) | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15381 | S09 - B. 존 고르기 시트 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15517 | S09 - C. 활동 고르기 시트 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15606 | S09 - D. 누른 직후 (체크 1초) | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15665 | S09 - E. 쉬는 중 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15718 | S09 - F. 종료 확인 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15780 | S09 - G. 오늘 종료 후 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15812 | S09 - H. 오프라인 (전송 대기) | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15868 | S09 - I. 시작 전 (예정) | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 291:15899 | S09 - J. 공동 기수가 바꿈 | 기존 | `bearer/board` | 프리뷰, 인증·현장 상태 쓰기 미실행; native Figma raster 없음 |
| 325:16719 | S10 - A. 처음 (빈 상태) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 325:16823 | S10 - B. 입력 완료 | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 325:16924 | S10 - C. 이름 중복 | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 325:17027 | S10 - D. 사진 업로드 중 | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 325:17132 | S10 - E. 저장 완료 | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 392:17037 | S10 - A. 처음 (빈 상태) (Dark) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 392:17076 | S10 - B. 입력 완료 (Dark) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 392:17115 | S10 - C. 이름 중복 (Dark) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 392:17154 | S10 - D. 사진 업로드 중 (Dark) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 392:17193 | S10 - E. 저장 완료 (Dark) | 기존 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 399:17313 | S13 - A. 알림 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17392 | S13 - B. 알림 · 기기 알림 꺼짐 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17483 | S13 - C. 잠금화면 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17535 | S13 - D. 계정 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17594 | S13 - E. 로그아웃 확인 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17663 | S13 - F. 기수 인증 코드 (입력 전) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17710 | S13 - G. 기수 인증 코드 (입력 중) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17755 | S13 - H. 기수 인증 코드 (틀림 · 2번 남음) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 399:17806 | S13 - I. 기수 인증 코드 (잠김 · 10분) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17620 | S13 - A. 알림 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17655 | S13 - B. 알림 · 기기 알림 꺼짐 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17691 | S13 - C. 잠금화면 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17710 | S13 - D. 계정 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17731 | S13 - E. 로그아웃 확인 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17754 | S13 - F. 기수 인증 코드 (입력 전) (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17769 | S13 - G. 기수 인증 코드 (입력 중) (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17784 | S13 - H. 기수 인증 코드 (틀림 · 2번 남음) (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 403:17800 | S13 - I. 기수 인증 코드 (잠김 · 10분) (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 419:19174 | S01 - A4. 페스티벌 전환 시트 | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 419:19242 | S01 - A4. 페스티벌 전환 시트 (Dark) | 기존 | `festival/liveboard + notificationinbox` | 프리뷰 데이터와 실제 서버 시점·알림 상태 다름; native Figma raster 없음 |
| 424:18662 | S06 - A. 기본 (전체 보기) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18693 | S06 - B. 존 선택 (깃발·크루 있음) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18724 | S06 - C. 여럿 모인 존 (+3 탭) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18755 | S06 - D. 빈 존 선택 | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18786 | S06 - E. 오래된 위치 (30분 넘음) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18817 | S06 - F. 팔로우·크루 없음 | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18848 | S06 - G. 오프라인 | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18883 | S06 - H. 깃발 기능 꺼짐 | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:18914 | S06 - J. 지도 바뀜 (팩 업데이트 필요) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 424:19827 | S06 - I. 지도 이미지 없음 (존 목록) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 430:20096 | S13 - J. 화면 모드 | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 430:20160 | S13 - J. 화면 모드 (Dark) | 기존 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 449:20000 | S06 - A. 기본 (전체 보기) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20030 | S06 - B. 존 선택 (깃발·크루 있음) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20064 | S06 - C. 여럿 모인 존 (+3 탭) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20099 | S06 - D. 빈 존 선택 (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20133 | S06 - E. 오래된 위치 (30분 넘음) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20166 | S06 - F. 팔로우·크루 없음 (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20192 | S06 - G. 오프라인 (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20223 | S06 - H. 깃발 기능 꺼짐 (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20246 | S06 - J. 지도 바뀜 (팩 업데이트 필요) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 449:20277 | S06 - I. 지도 이미지 없음 (존 목록) (Dark) | 기존 | `festival/zonemap` | 프리뷰, GPS/실제 지도 이미지 미검증; native Figma raster 없음 |
| 457:20853 | S07 - A. 기본 (크루장) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:20964 | S07 - B. 크루 만들기 (이름 입력) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:20996 | S07 - C. 혼자만 있음 | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21065 | S07 - D. 60분 업데이트 없음 | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21175 | S07 - E. "모여!" 존 고르기 | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21335 | S07 - F. 모여 요청 받음 (전체 길이) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21455 | S07 - G. 크루장 메뉴 (시트) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21590 | S07 - H. "모여!" 10분 쿨다운 | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 457:21703 | S07 - I. 종료 후 읽기 전용 | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21490 | S07 - A. 기본 (크루장) (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21514 | S07 - B. 크루 만들기 (이름 입력) (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21529 | S07 - C. 혼자만 있음 (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21556 | S07 - D. 60분 업데이트 없음 (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21580 | S07 - E. "모여!" 존 고르기 (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21606 | S07 - F. 모여 요청 받음 (전체 길이) (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21640 | S07 - G. 크루장 메뉴 (시트) (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21677 | S07 - H. "모여!" 10분 쿨다운 (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 459:21702 | S07 - I. 종료 후 읽기 전용 (Dark) | 기존 | `festival/crew + liveboard/crewcreate + liveboard/crewgather` | 프리뷰, 인증·멤버·실제 요청/쿨다운 미검증; native Figma raster 없음 |
| 461:22124 | S08 - A. 기본 (초대 링크로 진입) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 461:22159 | S08 - B. 만료된 링크 | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 461:22192 | S08 - C. 정원 초과 (12명) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 461:22225 | S08 - D. 이미 다른 크루에 있음 | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 461:22270 | S08 - E. 로그인 필요 | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 462:22209 | S08 - A. 기본 (초대 링크로 진입) (Dark) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 462:22237 | S08 - B. 만료된 링크 (Dark) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 462:22262 | S08 - C. 정원 초과 (12명) (Dark) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 462:22287 | S08 - D. 이미 다른 크루에 있음 (Dark) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 462:22317 | S08 - E. 로그인 필요 (Dark) | 기존 | `festival/crew/CrewJoinScreen` | 프리뷰, 실제 초대·가입 쓰기 미실행; native Figma raster 없음 |
| 601:23327 | S14 - A. 로그인 (첫 진입) · 케이스 1 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 601:23399 | S14 - B. 가입 정보 · 케이스 1 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 601:23458 | S14 - C. 기수 여부 · 케이스 1 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 601:23561 | S14 - A. 로그인 (첫 진입) · 케이스 1 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 601:23603 | S14 - B. 가입 정보 · 케이스 1 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 601:23662 | S14 - C. 기수 여부 · 케이스 1 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 604:23566 | S14 - D1. 깃발 프로필 등록 · 케이스 1 바로 로그인 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 604:23684 | S14 - D1. 깃발 프로필 등록 · 케이스 1 바로 로그인 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 618:23664 | S13 - 0. 설정 홈 (로그인) | 신규 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 618:23810 | S13 - 0. 설정 홈 (로그인) (Dark) | 신규 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 622:23769 | S14 - E1. 저장 완료 + 팩 받기 · 케이스 1 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:23815 | S14 - L2. 로그인 시트 · 케이스 2 나중에 로그인 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:23856 | S14 - B2. 가입 정보 · 케이스 2 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:23873 | S14 - C2. 기수 여부 · 케이스 2 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:23899 | S14 - D2. 깃발 프로필 등록 · 케이스 2 나중에 로그인 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:23947 | S14 - E2. 저장 완료 · 케이스 2 | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24044 | S14 - E1. 저장 완료 + 팩 받기 · 케이스 1 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24090 | S14 - L2. 로그인 시트 · 케이스 2 나중에 로그인 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24131 | S14 - B2. 가입 정보 · 케이스 2 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24148 | S14 - C2. 기수 여부 · 케이스 2 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24174 | S14 - D2. 깃발 프로필 등록 · 케이스 2 나중에 로그인 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 622:24222 | S14 - E2. 저장 완료 · 케이스 2 (Dark) | 신규 | `auth/login + signup + bearer/register` | 실제 최초 로그인 및 일부 프리뷰, OAuth/가입 상태 미검증; native Figma raster 없음 |
| 638:24510 | S13 - 0B. 설정 홈 · 로그아웃 | 신규 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 638:24564 | S13 - 0B. 설정 홈 · 로그아웃 (Dark) | 신규 | `profile/settings + account + appearance + notice` | 프리뷰, 실제 계정/권한/기기 설정 경로 미검증; native Figma raster 없음 |
| 645:24720 | S10 - F. 프로필 수정 (마이에서) | 신규 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |
| 645:24849 | S10 - F. 프로필 수정 (마이에서) (Dark) | 신규 | `bearer/profile + bearer/plan` | 프리뷰, 사진 권한/업로드·저장·이동 쓰기 미실행; native Figma raster 없음 |

## Sxx 외의 마이·팩·위젯 프레임

S11/S12는 최신 Design에서 Pack 명칭으로 관리한다. Sxx 230개에 이 목록을 추가해야 전체 화면군 범위가 된다.

| ID | 화면/상태 | 원본 대비 | Android 대응 | 검증 경계 |
|---|---|---|---|---|
| 302:15984 | More 마이 - A. 기본 (로그인 · 팩 2개) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 302:16114 | More 마이 - A. 기본 (로그인 · 팩 2개) (Dark) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:15893 | Pack - A. 가는 길 | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:15986 | Pack - B. 준비물 | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16109 | Pack - C. 준비물 편집 | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16228 | Pack - D. 팩 관리 (최신) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16314 | Pack - E. 팩 관리 (업데이트 있음) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16405 | Pack - F. 팩 삭제 확인 | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16502 | Pack - A. 가는 길 (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16514 | Pack - B. 준비물 (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16543 | Pack - C. 준비물 편집 (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16573 | Pack - D. 팩 관리 (최신) (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16592 | Pack - E. 팩 관리 (업데이트 있음) (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 313:16613 | Pack - F. 팩 삭제 확인 (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 471:22303 | Pack - G. 가는 길 · 지도 앱 없음 (S11) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 471:22378 | Pack - H. 준비물 · 전부 체크함 (S12) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 471:22516 | Pack - G. 가는 길 · 지도 앱 없음 (S11) (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 471:22528 | Pack - H. 준비물 · 전부 체크함 (S12) (Dark) | 기존 | `profile/packdetail` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 474:22617 | More 마이 - B. 로그아웃 (팩 2개) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 474:22754 | More 마이 - C. 받은 팩 없음 (로그인) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 474:22824 | More 마이 - B. 로그아웃 (팩 2개) (Dark) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 474:22873 | More 마이 - C. 받은 팩 없음 (로그인) (Dark) | 기존 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 618:23956 | More 마이 - D. 기수 (내 깃발 · 팩 2개) | 신규 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 618:24044 | More 마이 - D. 기수 (내 깃발 · 팩 2개) (Dark) | 신규 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 638:24747 | More 마이 - E. 기수 모드 끄기 확인 | 신규 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 638:24794 | More 마이 - E. 기수 모드 끄기 확인 (Dark) | 신규 | `profile/main` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 664:24858 | Lock Widget - A. 밝은 단색 | 신규 | `festival/widget (플랫폼 차이)` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 664:24905 | Lock Widget - B. 밝은 사진 · 파스텔 | 신규 | `festival/widget (플랫폼 차이)` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 664:24952 | Lock Widget - C. 밝고 어두운 경계 · 긴 이름 | 신규 | `festival/widget (플랫폼 차이)` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 664:25007 | Lock Widget - D. 어두운 기본 | 신규 | `festival/widget (플랫폼 차이)` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
| 664:25054 | Lock Widget - E. 사용자 틴트 (핑크) | 신규 | `festival/widget (플랫폼 차이)` | 대응 프리뷰 또는 미검증; 전체 길이·동적 상태·위젯 호스트 미검증 |
