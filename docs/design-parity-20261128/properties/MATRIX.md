# 261프레임 속성·실행 증거 목록

원본 canvas와 기존 parser 입력의 바이트 일치를 확인했다. 모든 프레임의 원시 속성 추출 완료는 렌더 검증 완료가 아니다. symbolData 오버라이드와 참조를 보존했지만 인스턴스 전개/상속/폰트 shaping을 완전히 해결하지 않았다. 후보 캡처는 문자열·데이터·컴포넌트 상태 차이가 있을 수 있으며 서버 저장 증거가 아니다. S09는 원본 자체의 어두운 기수 화면 후보를 사용한다.

| ID·상태 | 속성 | 실행 후보 | 판정 |
|---|---|---|---|
| 82:3880 S00 페스티벌 목록 - 전체 | [JSON](82_3880.json) · 노드13/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 110:427 S00 페스티벌 목록 - 전체_북마크 | [JSON](110_427.json) · 노드14/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 110:585 S00 페스티벌 목록 - 예매 완료 | [JSON](110_585.json) · 노드13/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 117:549 S00 검색 - 최근 검색어 | [JSON](117_549.json) · 노드18/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 117:622 S00 검색 - 결과 | [JSON](117_622.json) · 노드7/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 117:664 S00 검색 - 결과 없음 | [JSON](117_664.json) · 노드5/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 121:656 S00 페스티벌 목록 - 전체 (Dark) | [JSON](121_656.json) · 노드13/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 121:669 S00 페스티벌 목록 - 전체_북마크 (Dark) | [JSON](121_669.json) · 노드14/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 121:683 S00 페스티벌 목록 - 예매 완료 (Dark) | [JSON](121_683.json) · 노드13/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 121:696 S00 검색 - 최근 검색어 (Dark) | [JSON](121_696.json) · 노드18/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 121:714 S00 검색 - 결과 (Dark) | [JSON](121_714.json) · 노드7/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 121:721 S00 검색 - 결과 없음 (Dark) | [JSON](121_721.json) · 노드5/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 123:6386 S15 - 2. 깃발 | [JSON](123_6386.json) · 노드27/인스턴스15 | 없음 | 동일 상태 실행 증거 없음 |
| 123:6586 S15 - 3. 준비물 | [JSON](123_6586.json) · 노드41/인스턴스23 | 없음 | 동일 상태 실행 증거 없음 |
| 123:7268 S14-2 가입 정보 (닉네임, 약관 동의) | [JSON](123_7268.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 130:1060 S15 - 1. 내 일정 고르기 | [JSON](130_1060.json) · 노드22/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 136:1129 S15 - 1. 내 일정 고르기 (Dark) | [JSON](136_1129.json) · 노드22/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 147:1447 S14 로그인 시트 | [JSON](147_1447.json) · 노드41/인스턴스20 | [LoginSheetContentPreview light](../properties/reused/LoginSheet-LoginSheetContentPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 156:1579 S15 - 2. 깃발 (Dark) | [JSON](156_1579.json) · 노드27/인스턴스15 | 없음 | 동일 상태 실행 증거 없음 |
| 156:1704 S15 - 3. 준비물 (Dark) | [JSON](156_1704.json) · 노드41/인스턴스23 | 없음 | 동일 상태 실행 증거 없음 |
| 156:1810 S14 로그인 시트 (Dark) | [JSON](156_1810.json) · 노드41/인스턴스20 | [LoginSheetContentPreview dark](../properties/reused/LoginSheet-LoginSheetContentPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 156:2003 S14-2 가입 정보 (닉네임, 약관 동의) (Dark) | [JSON](156_2003.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 161:1972 S01 - A. 기본 | [JSON](161_1972.json) · 노드39/인스턴스25 | 없음 | 동일 상태 실행 증거 없음 |
| 166:2451 S01 - A2. 기수 계정 | [JSON](166_2451.json) · 노드39/인스턴스25 | [LiveBoardBearerPreview light](../properties/captures/LiveBoardBearerPreview-light-top.png)<br>[LiveBoardBearerPreview light](../properties/captures/LiveBoardBearerPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:2511 S01 - B. 시작 전 (개장·첫 공연 안내) | [JSON](166_2511.json) · 노드33/인스턴스22 | [LiveBoardBeforeOpeningPreview light](../resume/s01/LiveBoardBeforeOpeningPreview-light-top.png)<br>[LiveBoardBeforeOpeningPreview light](../resume/s01/LiveBoardBeforeOpeningPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:2777 S01 - C. 로그아웃 | [JSON](166_2777.json) · 노드27/인스턴스17 | [LiveBoardContentPreview light](../properties/reused/LiveBoardPreviews-LiveBoardContentPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:2901 S01 - D. 빈 상태 (크루·팔로우 없음) | [JSON](166_2901.json) · 노드25/인스턴스17 | [LiveBoardSignedInEmptyPreview light](../resume/s01/LiveBoardSignedInEmptyPreview-light-top.png)<br>[LiveBoardSignedInEmptyPreview light](../resume/s01/LiveBoardSignedInEmptyPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:3038 S01 - E. 종료 1시간 전 | [JSON](166_3038.json) · 노드40/인스턴스26 | 없음 | 동일 상태 실행 증거 없음 |
| 166:3122 S01 - F. 종료 후 | [JSON](166_3122.json) · 노드26/인스턴스17 | [LiveBoardEndedPreview light](../resume/s01/LiveBoardEndedPreview-light-top.png)<br>[LiveBoardEndedPreview light](../resume/s01/LiveBoardEndedPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:3379 S01 - G. 오프라인 | [JSON](166_3379.json) · 노드40/인스턴스26 | [LiveBoardOfflinePreview light](../resume/s01/LiveBoardOfflinePreview-light-end.png)<br>[LiveBoardOfflinePreview light](../resume/s01/LiveBoardOfflinePreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 166:3516 S01 - H. 깃발 기능 꺼짐 | [JSON](166_3516.json) · 노드24/인스턴스14 | [LiveBoardFlagsDisabledPreview light](../properties/captures/LiveBoardFlagsDisabledPreview-light-end.png)<br>[LiveBoardFlagsDisabledPreview light](../properties/captures/LiveBoardFlagsDisabledPreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 169:3744 S01 - C-1. 로그아웃 · 크루 로그인 시트 | [JSON](169_3744.json) · 노드29/인스턴스18 | 없음 | 동일 상태 실행 증거 없음 |
| 169:3810 S01 - C-2. 로그아웃 · 팔로우 로그인 시트 | [JSON](169_3810.json) · 노드29/인스턴스18 | 없음 | 동일 상태 실행 증거 없음 |
| 169:3876 S01-1 알림함 | [JSON](169_3876.json) · 노드16/인스턴스10 | [NotificationInboxListPreview light](../properties/reused/NotificationInboxPreviews-NotificationInboxListPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 173:4176 S01-1 알림함 · 선택 삭제 | [JSON](173_4176.json) · 노드19/인스턴스12 | [NotificationInboxSelectionPreview light](../properties/reused/NotificationInboxPreviews-NotificationInboxSelectionPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 173:4269 S01 - A3. 새 알림 (배지 · 상단 배너) | [JSON](173_4269.json) · 노드40/인스턴스26 | 없음 | 동일 상태 실행 증거 없음 |
| 173:4342 S01 - D-1. 깃발 안내 숨기기 확인 | [JSON](173_4342.json) · 노드19/인스턴스13 | [LiveBoardHideGuidePreview light](../resume/s01/LiveBoardHideGuidePreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:4636 S01 - A. 기본 (Dark) | [JSON](174_4636.json) · 노드39/인스턴스25 | 없음 | 동일 상태 실행 증거 없음 |
| 174:4937 S01 - A2. 기수 계정 (Dark) | [JSON](174_4937.json) · 노드39/인스턴스25 | [LiveBoardBearerPreview dark](../properties/captures/LiveBoardBearerPreview-dark-top.png)<br>[LiveBoardBearerPreview dark](../properties/captures/LiveBoardBearerPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:5243 S01 - B. 시작 전 (개장·첫 공연 안내) (Dark) | [JSON](174_5243.json) · 노드33/인스턴스22 | [LiveBoardBeforeOpeningPreview dark](../resume/s01/LiveBoardBeforeOpeningPreview-dark-top.png)<br>[LiveBoardBeforeOpeningPreview dark](../resume/s01/LiveBoardBeforeOpeningPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:5499 S01 - C. 로그아웃 (Dark) | [JSON](174_5499.json) · 노드27/인스턴스17 | [LiveBoardContentPreview dark](../properties/reused/LiveBoardPreviews-LiveBoardContentPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:5669 S01 - D. 빈 상태 (크루·팔로우 없음) (Dark) | [JSON](174_5669.json) · 노드25/인스턴스17 | [LiveBoardSignedInEmptyPreview dark](../resume/s01/LiveBoardSignedInEmptyPreview-dark-top.png)<br>[LiveBoardSignedInEmptyPreview dark](../resume/s01/LiveBoardSignedInEmptyPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:5850 S01 - E. 종료 1시간 전 (Dark) | [JSON](174_5850.json) · 노드40/인스턴스26 | 없음 | 동일 상태 실행 증거 없음 |
| 174:6165 S01 - F. 종료 후 (Dark) | [JSON](174_6165.json) · 노드26/인스턴스17 | [LiveBoardEndedPreview dark](../resume/s01/LiveBoardEndedPreview-dark-top.png)<br>[LiveBoardEndedPreview dark](../resume/s01/LiveBoardEndedPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:6384 S01 - G. 오프라인 (Dark) | [JSON](174_6384.json) · 노드40/인스턴스26 | [LiveBoardOfflinePreview dark](../resume/s01/LiveBoardOfflinePreview-dark-top.png)<br>[LiveBoardOfflinePreview dark](../resume/s01/LiveBoardOfflinePreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:6689 S01 - H. 깃발 기능 꺼짐 (Dark) | [JSON](174_6689.json) · 노드24/인스턴스14 | [LiveBoardFlagsDisabledPreview dark](../properties/captures/LiveBoardFlagsDisabledPreview-dark-end.png)<br>[LiveBoardFlagsDisabledPreview dark](../properties/captures/LiveBoardFlagsDisabledPreview-dark-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:6860 S01 - C-1. 로그아웃 · 크루 로그인 시트 (Dark) | [JSON](174_6860.json) · 노드29/인스턴스18 | 없음 | 동일 상태 실행 증거 없음 |
| 174:7067 S01 - C-2. 로그아웃 · 팔로우 로그인 시트 (Dark) | [JSON](174_7067.json) · 노드29/인스턴스18 | 없음 | 동일 상태 실행 증거 없음 |
| 174:7274 S01-1 알림함 (Dark) | [JSON](174_7274.json) · 노드16/인스턴스10 | [NotificationInboxListPreview dark](../properties/reused/NotificationInboxPreviews-NotificationInboxListPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:7360 S01-1 알림함 · 선택 삭제 (Dark) | [JSON](174_7360.json) · 노드19/인스턴스12 | [NotificationInboxSelectionPreview dark](../properties/reused/NotificationInboxPreviews-NotificationInboxSelectionPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 174:7455 S01 - A3. 새 알림 (배지 · 상단 배너) (Dark) | [JSON](174_7455.json) · 노드40/인스턴스26 | 없음 | 동일 상태 실행 증거 없음 |
| 174:7766 S01 - D-1. 깃발 안내 숨기기 확인 (Dark) | [JSON](174_7766.json) · 노드19/인스턴스13 | [LiveBoardHideGuidePreview dark](../resume/s01/LiveBoardHideGuidePreview-dark-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 188:11870 S02 - A. 기본 | [JSON](188_11870.json) · 노드59/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 196:7591 S02 - B. 내 일정만 | [JSON](196_7591.json) · 노드59/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 196:7711 S02 - C. 시간표 변경 | [JSON](196_7711.json) · 노드61/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 196:7873 S02 - D. 일정 겹침 | [JSON](196_7873.json) · 노드62/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 196:8002 S02 - E. 시간표 공개 전 | [JSON](196_8002.json) · 노드25/인스턴스15 | 없음 | 동일 상태 실행 증거 없음 |
| 196:8118 S02 - F. 무대 3개 (가로 스크롤) | [JSON](196_8118.json) · 노드64/인스턴스24 | 없음 | 동일 상태 실행 증거 없음 |
| 196:8252 S02 - G. 오프라인 | [JSON](196_8252.json) · 노드60/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8025 S02 - A. 기본 (Dark) | [JSON](215_8025.json) · 노드59/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8169 S02 - B. 내 일정만 (Dark) | [JSON](215_8169.json) · 노드59/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8313 S02 - C. 시간표 변경 (Dark) | [JSON](215_8313.json) · 노드61/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8472 S02 - D. 일정 겹침 (Dark) | [JSON](215_8472.json) · 노드62/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8617 S02 - E. 시간표 공개 전 (Dark) | [JSON](215_8617.json) · 노드25/인스턴스15 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8701 S02 - F. 무대 3개 (가로 스크롤) (Dark) | [JSON](215_8701.json) · 노드64/인스턴스24 | 없음 | 동일 상태 실행 증거 없음 |
| 215:8861 S02 - G. 오프라인 (Dark) | [JSON](215_8861.json) · 노드60/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 220:12289 S03 - A. 기본 (내 일정 아님) | [JSON](220_12289.json) · 노드61/인스턴스21 | [SetDetailUpcomingPreview light](../properties/reused/TimetableSetDetailPreviews-SetDetailUpcomingPreview-light-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 220:12383 S03 - B. 내 일정에 넣음 (토스트) | [JSON](220_12383.json) · 노드62/인스턴스22 | [SetDetailScheduledPreview light](../properties/reused/TimetableSetDetailPreviews-SetDetailScheduledPreview-light-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 220:12574 S03 - C. 일정 겹침 | [JSON](220_12574.json) · 노드64/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 220:12679 S03 - D. 시간 변경 | [JSON](220_12679.json) · 노드63/인스턴스22 | [SetDetailChangedPreview light](../properties/reused/TimetableSetDetailPreviews-SetDetailChangedPreview-light-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 220:12779 S03 - E. 메모 없음 (공연 중) | [JSON](220_12779.json) · 노드61/인스턴스21 | [SetDetailLivePreview light](../properties/reused/TimetableSetDetailPreviews-SetDetailLivePreview-light-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 220:12873 S03 - F. 끝난 공연 | [JSON](220_12873.json) · 노드61/인스턴스21 | [SetDetailEndedPreview light](../properties/reused/TimetableSetDetailPreviews-SetDetailEndedPreview-light-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 220:12967 S03 - G. 라이브 보드에서 열림 | [JSON](220_12967.json) · 노드43/인스턴스25 | 없음 | 동일 상태 실행 증거 없음 |
| 222:9692 S03 - A. 기본 (내 일정 아님) (Dark) | [JSON](222_9692.json) · 노드61/인스턴스21 | [SetDetailUpcomingPreview dark](../properties/reused/TimetableSetDetailPreviews-SetDetailUpcomingPreview-dark-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 222:9871 S03 - B. 내 일정에 넣음 (토스트) (Dark) | [JSON](222_9871.json) · 노드62/인스턴스22 | [SetDetailScheduledPreview dark](../properties/reused/TimetableSetDetailPreviews-SetDetailScheduledPreview-dark-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 222:10059 S03 - C. 일정 겹침 (Dark) | [JSON](222_10059.json) · 노드64/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 222:10247 S03 - D. 시간 변경 (Dark) | [JSON](222_10247.json) · 노드63/인스턴스22 | [SetDetailChangedPreview dark](../properties/reused/TimetableSetDetailPreviews-SetDetailChangedPreview-dark-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 222:10445 S03 - E. 메모 없음 (공연 중) (Dark) | [JSON](222_10445.json) · 노드61/인스턴스21 | [SetDetailLivePreview dark](../properties/reused/TimetableSetDetailPreviews-SetDetailLivePreview-dark-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 222:10622 S03 - F. 끝난 공연 (Dark) | [JSON](222_10622.json) · 노드61/인스턴스21 | [SetDetailEndedPreview dark](../properties/reused/TimetableSetDetailPreviews-SetDetailEndedPreview-dark-stable.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 222:10801 S03 - G. 라이브 보드에서 열림 (Dark) | [JSON](222_10801.json) · 노드43/인스턴스25 | 없음 | 동일 상태 실행 증거 없음 |
| 226:10724 S04 - A. 기본 | [JSON](226_10724.json) · 노드27/인스턴스19 | [FlagLoadedPreview light](../properties/reused/FlagPreviews-FlagLoadedPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 226:11025 S04 - B. 성향 필터 (슬램) | [JSON](226_11025.json) · 노드22/인스턴스14 | 없음 | 동일 상태 실행 증거 없음 |
| 226:11181 S04 - C. 로그아웃 · 팔로우 로그인 시트 | [JSON](226_11181.json) · 노드29/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 226:11816 S04 - E. 오프라인 (프로필만) | [JSON](226_11816.json) · 노드28/인스턴스20 | [FlagOfflinePreview light](../properties/reused/FlagPreviews-FlagOfflinePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 226:12118 S04 - F. 오늘 종료 (공연 끝난 뒤) | [JSON](226_12118.json) · 노드27/인스턴스19 | 없음 | 동일 상태 실행 증거 없음 |
| 229:15286 S04 - A-1. 정렬 메뉴 열림 | [JSON](229_15286.json) · 노드28/인스턴스20 | [FlagSortMenuPreview light](../properties/reused/FlagPreviews-FlagSortMenuPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 230:12008 S04 - A. 기본 (Dark) | [JSON](230_12008.json) · 노드27/인스턴스19 | [FlagLoadedPreview dark](../properties/reused/FlagPreviews-FlagLoadedPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 230:12265 S04 - B. 성향 필터 (슬램) (Dark) | [JSON](230_12265.json) · 노드22/인스턴스14 | 없음 | 동일 상태 실행 증거 없음 |
| 230:12409 S04 - C. 로그아웃 · 팔로우 로그인 시트 (Dark) | [JSON](230_12409.json) · 노드29/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 230:12703 S04 - E. 오프라인 (프로필만) (Dark) | [JSON](230_12703.json) · 노드28/인스턴스20 | [FlagOfflinePreview dark](../properties/reused/FlagPreviews-FlagOfflinePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 230:12910 S04 - F. 오늘 종료 (공연 끝난 뒤) (Dark) | [JSON](230_12910.json) · 노드27/인스턴스19 | 없음 | 동일 상태 실행 증거 없음 |
| 230:13167 S04 - A-1. 정렬 메뉴 열림 (Dark) | [JSON](230_13167.json) · 노드28/인스턴스20 | [FlagSortMenuPreview dark](../properties/reused/FlagPreviews-FlagSortMenuPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 264:13581 S05 - A. 기본 (팔로우 전) | [JSON](264_13581.json) · 노드17/인스턴스10 | [FlagDetailLoadedPreview light](../properties/reused/FlagDetailPreviews-FlagDetailLoadedPreview-light.png)<br>[FlagDetailLoadedPreview light](../resume/final/FlagDetailLoadedPreview-light-end.png)<br>[FlagDetailLoadedPreview light](../resume/final/FlagDetailLoadedPreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 264:13689 S05 - B. 팔로잉 · 잠금화면 표시 켜짐 | [JSON](264_13689.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 264:13805 S05 - C. 오래된 위치 (32분 전) | [JSON](264_13805.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 264:13916 S05 - D. 오늘 계획 비공개 | [JSON](264_13916.json) · 노드13/인스턴스7 | 없음 | 동일 상태 실행 증거 없음 |
| 264:13989 S05 - E. 신고 사유 선택 | [JSON](264_13989.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 264:14097 S05 - F. 쉬는 중 | [JSON](264_14097.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 264:14207 S05 - G. 오늘 종료 | [JSON](264_14207.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 264:14308 S05 - H. 오프라인 | [JSON](264_14308.json) · 노드18/인스턴스11 | [FlagDetailOfflinePreview light](../properties/reused/FlagDetailPreviews-FlagDetailOfflinePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 264:14420 S05 - I. 로그인 필요 (팔로우 탭) | [JSON](264_14420.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 266:14156 S05 - A→B. 팔로우 직후 · 토스트 | [JSON](266_14156.json) · 노드18/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 267:14265 S05 - A-스크롤. 사진이 Top Bar 아래로 (글래스) | [JSON](267_14265.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14298 S05 - A. 기본 (팔로우 전) (Dark) | [JSON](268_14298.json) · 노드17/인스턴스10 | [FlagDetailLoadedPreview dark](../properties/reused/FlagDetailPreviews-FlagDetailLoadedPreview-dark.png)<br>[FlagDetailLoadedPreview dark](../resume/final/FlagDetailLoadedPreview-dark-top.png)<br>[FlagDetailLoadedPreview dark](../resume/final/FlagDetailLoadedPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 268:14315 S05 - A-스크롤. 사진이 Top Bar 아래로 (글래스) (Dark) | [JSON](268_14315.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14332 S05 - A→B. 팔로우 직후 · 토스트 (Dark) | [JSON](268_14332.json) · 노드18/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14350 S05 - B. 팔로잉 · 잠금화면 표시 켜짐 (Dark) | [JSON](268_14350.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14369 S05 - C. 오래된 위치 (32분 전) (Dark) | [JSON](268_14369.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14386 S05 - D. 오늘 계획 비공개 (Dark) | [JSON](268_14386.json) · 노드13/인스턴스7 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14399 S05 - E. 신고 사유 선택 (Dark) | [JSON](268_14399.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14418 S05 - F. 쉬는 중 (Dark) | [JSON](268_14418.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14435 S05 - G. 오늘 종료 (Dark) | [JSON](268_14435.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 268:14452 S05 - H. 오프라인 (Dark) | [JSON](268_14452.json) · 노드18/인스턴스11 | [FlagDetailOfflinePreview dark](../properties/reused/FlagDetailPreviews-FlagDetailOfflinePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 268:14470 S05 - I. 로그인 필요 (팔로우 탭) (Dark) | [JSON](268_14470.json) · 노드19/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 291:15323 S09 - A. 기본 (활동 중) | [JSON](291_15323.json) · 노드15/인스턴스9 | [BearerBoardActivePreview dark](../properties/reused/BearerBoardPreviews-BearerBoardActivePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15381 S09 - B. 존 고르기 시트 | [JSON](291_15381.json) · 노드17/인스턴스10 | [BearerZonePickerPreview dark](../properties/reused/BearerBoardPreviews-BearerZonePickerPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15517 S09 - C. 활동 고르기 시트 | [JSON](291_15517.json) · 노드17/인스턴스10 | [BearerActivityPickerPreview dark](../properties/reused/BearerBoardPreviews-BearerActivityPickerPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15606 S09 - D. 누른 직후 (체크 1초) | [JSON](291_15606.json) · 노드16/인스턴스10 | [BearerBoardCheckPreview dark](../properties/reused/BearerBoardPreviews-BearerBoardCheckPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15665 S09 - E. 쉬는 중 | [JSON](291_15665.json) · 노드15/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 291:15718 S09 - F. 종료 확인 | [JSON](291_15718.json) · 노드17/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 291:15780 S09 - G. 오늘 종료 후 | [JSON](291_15780.json) · 노드10/인스턴스6 | 없음 | 동일 상태 실행 증거 없음 |
| 291:15812 S09 - H. 오프라인 (전송 대기) | [JSON](291_15812.json) · 노드16/인스턴스10 | [BearerBoardRestingOfflinePreview dark](../properties/reused/BearerBoardPreviews-BearerBoardRestingOfflinePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15868 S09 - I. 시작 전 (예정) | [JSON](291_15868.json) · 노드10/인스턴스6 | [BearerBoardScheduledPreview dark](../properties/reused/BearerBoardPreviews-BearerBoardScheduledPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 291:15899 S09 - J. 공동 기수가 바꿈 | [JSON](291_15899.json) · 노드15/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 302:15984 More 마이 - A. 기본 (로그인 · 팩 2개) | [JSON](302_15984.json) · 노드22/인스턴스7 | 없음 | 동일 상태 실행 증거 없음 |
| 302:16114 More 마이 - A. 기본 (로그인 · 팩 2개) (Dark) | [JSON](302_16114.json) · 노드22/인스턴스7 | 없음 | 동일 상태 실행 증거 없음 |
| 313:15893 Pack - A. 가는 길 | [JSON](313_15893.json) · 노드12/인스턴스10 | [PackDetailDirectionsPreview light](../properties/reused/PackDetailPreviews-PackDetailDirectionsPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:15986 Pack - B. 준비물 | [JSON](313_15986.json) · 노드29/인스턴스22 | [PackDetailChecklistPreview light](../properties/reused/PackDetailPreviews-PackDetailChecklistPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:16109 Pack - C. 준비물 편집 | [JSON](313_16109.json) · 노드30/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 313:16228 Pack - D. 팩 관리 (최신) | [JSON](313_16228.json) · 노드19/인스턴스12 | [PackDetailManagePreview light](../properties/reused/PackDetailPreviews-PackDetailManagePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:16314 Pack - E. 팩 관리 (업데이트 있음) | [JSON](313_16314.json) · 노드21/인스턴스12 | 없음 | 동일 상태 실행 증거 없음 |
| 313:16405 Pack - F. 팩 삭제 확인 | [JSON](313_16405.json) · 노드21/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 313:16502 Pack - A. 가는 길 (Dark) | [JSON](313_16502.json) · 노드12/인스턴스10 | [PackDetailDirectionsPreview dark](../properties/reused/PackDetailPreviews-PackDetailDirectionsPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:16514 Pack - B. 준비물 (Dark) | [JSON](313_16514.json) · 노드29/인스턴스22 | [PackDetailChecklistPreview dark](../properties/reused/PackDetailPreviews-PackDetailChecklistPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:16543 Pack - C. 준비물 편집 (Dark) | [JSON](313_16543.json) · 노드30/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 313:16573 Pack - D. 팩 관리 (최신) (Dark) | [JSON](313_16573.json) · 노드19/인스턴스12 | [PackDetailManagePreview dark](../properties/reused/PackDetailPreviews-PackDetailManagePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 313:16592 Pack - E. 팩 관리 (업데이트 있음) (Dark) | [JSON](313_16592.json) · 노드21/인스턴스12 | 없음 | 동일 상태 실행 증거 없음 |
| 313:16613 Pack - F. 팩 삭제 확인 (Dark) | [JSON](313_16613.json) · 노드21/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 325:16719 S10 - A. 처음 (빈 상태) | [JSON](325_16719.json) · 노드50/인스턴스27 | [BearerProfileEmptyPreview light](../properties/reused/BearerProfilePreviews-BearerProfileEmptyPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 325:16823 S10 - B. 입력 완료 | [JSON](325_16823.json) · 노드50/인스턴스27 | [BearerProfileFilledPreview light](../properties/reused/BearerProfilePreviews-BearerProfileFilledPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 325:16924 S10 - C. 이름 중복 | [JSON](325_16924.json) · 노드50/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 325:17027 S10 - D. 사진 업로드 중 | [JSON](325_17027.json) · 노드50/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 325:17132 S10 - E. 저장 완료 | [JSON](325_17132.json) · 노드12/인스턴스6 | [BearerProfileDonePreview light](../properties/reused/BearerProfilePreviews-BearerProfileDonePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 392:17037 S10 - A. 처음 (빈 상태) (Dark) | [JSON](392_17037.json) · 노드50/인스턴스27 | [BearerProfileEmptyPreview dark](../properties/reused/BearerProfilePreviews-BearerProfileEmptyPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 392:17076 S10 - B. 입력 완료 (Dark) | [JSON](392_17076.json) · 노드50/인스턴스27 | [BearerProfileFilledPreview dark](../properties/reused/BearerProfilePreviews-BearerProfileFilledPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 392:17115 S10 - C. 이름 중복 (Dark) | [JSON](392_17115.json) · 노드50/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 392:17154 S10 - D. 사진 업로드 중 (Dark) | [JSON](392_17154.json) · 노드50/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 392:17193 S10 - E. 저장 완료 (Dark) | [JSON](392_17193.json) · 노드12/인스턴스6 | [BearerProfileDonePreview dark](../properties/reused/BearerProfilePreviews-BearerProfileDonePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 399:17313 S13 - A. 알림 | [JSON](399_17313.json) · 노드35/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 399:17392 S13 - B. 알림 · 기기 알림 꺼짐 | [JSON](399_17392.json) · 노드36/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 399:17483 S13 - C. 잠금화면 | [JSON](399_17483.json) · 노드19/인스턴스5 | 없음 | 동일 상태 실행 증거 없음 |
| 399:17535 S13 - D. 계정 | [JSON](399_17535.json) · 노드21/인스턴스7 | [AccountSettingsSignedInPreview light](../properties/reused/AccountSettingsPreviews-AccountSettingsSignedInPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 399:17594 S13 - E. 로그아웃 확인 | [JSON](399_17594.json) · 노드23/인스턴스8 | 없음 | 동일 상태 실행 증거 없음 |
| 399:17663 S13 - F. 기수 인증 코드 (입력 전) | [JSON](399_17663.json) · 노드15/인스턴스6 | [BearerClaimEmptyPreview light](../properties/reused/BearerClaimPreviews-BearerClaimEmptyPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 399:17710 S13 - G. 기수 인증 코드 (입력 중) | [JSON](399_17710.json) · 노드15/인스턴스6 | [BearerClaimTypingPreview light](../properties/reused/BearerClaimPreviews-BearerClaimTypingPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 399:17755 S13 - H. 기수 인증 코드 (틀림 · 2번 남음) | [JSON](399_17755.json) · 노드16/인스턴스7 | [BearerClaimInvalidPreview light](../properties/reused/BearerClaimPreviews-BearerClaimInvalidPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 399:17806 S13 - I. 기수 인증 코드 (잠김 · 10분) | [JSON](399_17806.json) · 노드16/인스턴스7 | [BearerClaimLockedPreview light](../properties/reused/BearerClaimPreviews-BearerClaimLockedPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 403:17620 S13 - A. 알림 (Dark) | [JSON](403_17620.json) · 노드35/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 403:17655 S13 - B. 알림 · 기기 알림 꺼짐 (Dark) | [JSON](403_17655.json) · 노드36/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 403:17691 S13 - C. 잠금화면 (Dark) | [JSON](403_17691.json) · 노드19/인스턴스5 | 없음 | 동일 상태 실행 증거 없음 |
| 403:17710 S13 - D. 계정 (Dark) | [JSON](403_17710.json) · 노드21/인스턴스7 | [AccountSettingsSignedInPreview dark](../properties/reused/AccountSettingsPreviews-AccountSettingsSignedInPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 403:17731 S13 - E. 로그아웃 확인 (Dark) | [JSON](403_17731.json) · 노드23/인스턴스8 | 없음 | 동일 상태 실행 증거 없음 |
| 403:17754 S13 - F. 기수 인증 코드 (입력 전) (Dark) | [JSON](403_17754.json) · 노드15/인스턴스6 | [BearerClaimEmptyPreview dark](../properties/reused/BearerClaimPreviews-BearerClaimEmptyPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 403:17769 S13 - G. 기수 인증 코드 (입력 중) (Dark) | [JSON](403_17769.json) · 노드15/인스턴스6 | [BearerClaimTypingPreview dark](../properties/reused/BearerClaimPreviews-BearerClaimTypingPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 403:17784 S13 - H. 기수 인증 코드 (틀림 · 2번 남음) (Dark) | [JSON](403_17784.json) · 노드16/인스턴스7 | [BearerClaimInvalidPreview dark](../properties/reused/BearerClaimPreviews-BearerClaimInvalidPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 403:17800 S13 - I. 기수 인증 코드 (잠김 · 10분) (Dark) | [JSON](403_17800.json) · 노드16/인스턴스7 | [BearerClaimLockedPreview dark](../properties/reused/BearerClaimPreviews-BearerClaimLockedPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 419:19174 S01 - A4. 페스티벌 전환 시트 | [JSON](419_19174.json) · 노드41/인스턴스26 | [LiveBoardSwitcherPreview light](../resume/s01/LiveBoardSwitcherPreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 419:19242 S01 - A4. 페스티벌 전환 시트 (Dark) | [JSON](419_19242.json) · 노드41/인스턴스26 | [LiveBoardSwitcherPreview dark](../resume/s01/LiveBoardSwitcherPreview-dark-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 424:18662 S06 - A. 기본 (전체 보기) | [JSON](424_18662.json) · 노드30/인스턴스28 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18693 S06 - B. 존 선택 (깃발·크루 있음) | [JSON](424_18693.json) · 노드34/인스턴스30 | [ZoneMapSelectedPreview light](../properties/reused/ZoneMapPreviews-ZoneMapSelectedPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 424:18724 S06 - C. 여럿 모인 존 (+3 탭) | [JSON](424_18724.json) · 노드35/인스턴스31 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18755 S06 - D. 빈 존 선택 | [JSON](424_18755.json) · 노드34/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18786 S06 - E. 오래된 위치 (30분 넘음) | [JSON](424_18786.json) · 노드33/인스턴스28 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18817 S06 - F. 팔로우·크루 없음 | [JSON](424_18817.json) · 노드26/인스턴스24 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18848 S06 - G. 오프라인 | [JSON](424_18848.json) · 노드31/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18883 S06 - H. 깃발 기능 꺼짐 | [JSON](424_18883.json) · 노드23/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 424:18914 S06 - J. 지도 바뀜 (팩 업데이트 필요) | [JSON](424_18914.json) · 노드31/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 424:19827 S06 - I. 지도 이미지 없음 (존 목록) | [JSON](424_19827.json) · 노드35/인스턴스14 | [ZoneMapListPreview light](../properties/reused/ZoneMapPreviews-ZoneMapListPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 430:20096 S13 - J. 화면 모드 | [JSON](430_20096.json) · 노드18/인스턴스6 | [AppearanceSettingsPreview light](../properties/reused/AppearanceSettingsPreviews-AppearanceSettingsPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 430:20160 S13 - J. 화면 모드 (Dark) | [JSON](430_20160.json) · 노드18/인스턴스6 | [AppearanceSettingsPreview dark](../properties/reused/AppearanceSettingsPreviews-AppearanceSettingsPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 449:20000 S06 - A. 기본 (전체 보기) (Dark) | [JSON](449_20000.json) · 노드30/인스턴스28 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20030 S06 - B. 존 선택 (깃발·크루 있음) (Dark) | [JSON](449_20030.json) · 노드34/인스턴스30 | [ZoneMapSelectedPreview dark](../properties/reused/ZoneMapPreviews-ZoneMapSelectedPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 449:20064 S06 - C. 여럿 모인 존 (+3 탭) (Dark) | [JSON](449_20064.json) · 노드35/인스턴스31 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20099 S06 - D. 빈 존 선택 (Dark) | [JSON](449_20099.json) · 노드34/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20133 S06 - E. 오래된 위치 (30분 넘음) (Dark) | [JSON](449_20133.json) · 노드33/인스턴스28 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20166 S06 - F. 팔로우·크루 없음 (Dark) | [JSON](449_20166.json) · 노드26/인스턴스24 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20192 S06 - G. 오프라인 (Dark) | [JSON](449_20192.json) · 노드31/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20223 S06 - H. 깃발 기능 꺼짐 (Dark) | [JSON](449_20223.json) · 노드23/인스턴스21 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20246 S06 - J. 지도 바뀜 (팩 업데이트 필요) (Dark) | [JSON](449_20246.json) · 노드31/인스턴스29 | 없음 | 동일 상태 실행 증거 없음 |
| 449:20277 S06 - I. 지도 이미지 없음 (존 목록) (Dark) | [JSON](449_20277.json) · 노드35/인스턴스14 | [ZoneMapListPreview dark](../properties/reused/ZoneMapPreviews-ZoneMapListPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 457:20853 S07 - A. 기본 (크루장) | [JSON](457_20853.json) · 노드24/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 457:20964 S07 - B. 크루 만들기 (이름 입력) | [JSON](457_20964.json) · 노드15/인스턴스5 | [CrewCreateNamingPreview light](../properties/reused/CrewPreviews-CrewCreateNamingPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 457:20996 S07 - C. 혼자만 있음 | [JSON](457_20996.json) · 노드27/인스턴스12 | 없음 | 동일 상태 실행 증거 없음 |
| 457:21065 S07 - D. 60분 업데이트 없음 | [JSON](457_21065.json) · 노드24/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 457:21175 S07 - E. "모여!" 존 고르기 | [JSON](457_21175.json) · 노드26/인스턴스14 | [CrewGatherPreview light](../properties/reused/CrewPreviews-CrewGatherPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 457:21335 S07 - F. 모여 요청 받음 (전체 길이) | [JSON](457_21335.json) · 노드34/인스턴스14 | [CrewGatherReceivedPreview light](../properties/reused/CrewPreviews-CrewGatherReceivedPreview-light.png)<br>[CrewGatherReceivedPreview light](../resume/final/CrewGatherReceivedPreview-light-top.png)<br>[CrewGatherReceivedPreview light](../resume/final/CrewGatherReceivedPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 457:21455 S07 - G. 크루장 메뉴 (시트) | [JSON](457_21455.json) · 노드37/인스턴스19 | [CrewMenuPreview light](../properties/reused/CrewPreviews-CrewMenuPreview-light.png)<br>[CrewMenuPreview light](../resume/final/CrewMenuPreview-light-top.png)<br>[CrewMenuPreview light](../resume/final/CrewMenuPreview-light-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 457:21590 S07 - H. "모여!" 10분 쿨다운 | [JSON](457_21590.json) · 노드25/인스턴스14 | 없음 | 동일 상태 실행 증거 없음 |
| 457:21703 S07 - I. 종료 후 읽기 전용 | [JSON](457_21703.json) · 노드16/인스턴스8 | [CrewArchivedPreview light](../properties/reused/CrewPreviews-CrewArchivedPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 459:21490 S07 - A. 기본 (크루장) (Dark) | [JSON](459_21490.json) · 노드24/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 459:21514 S07 - B. 크루 만들기 (이름 입력) (Dark) | [JSON](459_21514.json) · 노드15/인스턴스5 | [CrewCreateNamingPreview dark](../properties/reused/CrewPreviews-CrewCreateNamingPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 459:21529 S07 - C. 혼자만 있음 (Dark) | [JSON](459_21529.json) · 노드27/인스턴스12 | 없음 | 동일 상태 실행 증거 없음 |
| 459:21556 S07 - D. 60분 업데이트 없음 (Dark) | [JSON](459_21556.json) · 노드24/인스턴스13 | 없음 | 동일 상태 실행 증거 없음 |
| 459:21580 S07 - E. "모여!" 존 고르기 (Dark) | [JSON](459_21580.json) · 노드26/인스턴스14 | [CrewGatherPreview dark](../properties/reused/CrewPreviews-CrewGatherPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 459:21606 S07 - F. 모여 요청 받음 (전체 길이) (Dark) | [JSON](459_21606.json) · 노드34/인스턴스14 | [CrewGatherReceivedPreview dark](../properties/reused/CrewPreviews-CrewGatherReceivedPreview-dark.png)<br>[CrewGatherReceivedPreview dark](../resume/final/CrewGatherReceivedPreview-dark-end.png)<br>[CrewGatherReceivedPreview dark](../resume/final/CrewGatherReceivedPreview-dark-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 459:21640 S07 - G. 크루장 메뉴 (시트) (Dark) | [JSON](459_21640.json) · 노드37/인스턴스19 | [CrewMenuPreview dark](../properties/reused/CrewPreviews-CrewMenuPreview-dark-recheck.png)<br>[CrewMenuPreview dark](../resume/final/CrewMenuPreview-dark-top.png)<br>[CrewMenuPreview dark](../resume/final/CrewMenuPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 459:21677 S07 - H. "모여!" 10분 쿨다운 (Dark) | [JSON](459_21677.json) · 노드25/인스턴스14 | 없음 | 동일 상태 실행 증거 없음 |
| 459:21702 S07 - I. 종료 후 읽기 전용 (Dark) | [JSON](459_21702.json) · 노드16/인스턴스8 | [CrewArchivedPreview dark](../properties/reused/CrewPreviews-CrewArchivedPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 461:22124 S08 - A. 기본 (초대 링크로 진입) | [JSON](461_22124.json) · 노드28/인스턴스9 | [CrewJoinPreview light](../properties/reused/CrewPreviews-CrewJoinPreview-light.png)<br>[CrewJoinPreview light](../resume/final/CrewJoinPreview-light-end.png)<br>[CrewJoinPreview light](../resume/final/CrewJoinPreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 461:22159 S08 - B. 만료된 링크 | [JSON](461_22159.json) · 노드25/인스턴스8 | [CrewJoinExpiredPreview light](../properties/reused/CrewPreviews-CrewJoinExpiredPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 461:22192 S08 - C. 정원 초과 (12명) | [JSON](461_22192.json) · 노드25/인스턴스8 | [CrewJoinFullPreview light](../properties/reused/CrewPreviews-CrewJoinFullPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 461:22225 S08 - D. 이미 다른 크루에 있음 | [JSON](461_22225.json) · 노드30/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 461:22270 S08 - E. 로그인 필요 | [JSON](461_22270.json) · 노드30/인스턴스10 | [CrewJoinGuestPreview light](../properties/captures/CrewJoinGuestPreview-light-end.png)<br>[CrewJoinGuestPreview light](../properties/captures/CrewJoinGuestPreview-light-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 462:22209 S08 - A. 기본 (초대 링크로 진입) (Dark) | [JSON](462_22209.json) · 노드28/인스턴스9 | [CrewJoinPreview dark](../properties/reused/CrewPreviews-CrewJoinPreview-dark.png)<br>[CrewJoinPreview dark](../resume/final/CrewJoinPreview-dark-end.png)<br>[CrewJoinPreview dark](../resume/final/CrewJoinPreview-dark-top.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 462:22237 S08 - B. 만료된 링크 (Dark) | [JSON](462_22237.json) · 노드25/인스턴스8 | [CrewJoinExpiredPreview dark](../properties/reused/CrewPreviews-CrewJoinExpiredPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 462:22262 S08 - C. 정원 초과 (12명) (Dark) | [JSON](462_22262.json) · 노드25/인스턴스8 | [CrewJoinFullPreview dark](../properties/reused/CrewPreviews-CrewJoinFullPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 462:22287 S08 - D. 이미 다른 크루에 있음 (Dark) | [JSON](462_22287.json) · 노드30/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 462:22317 S08 - E. 로그인 필요 (Dark) | [JSON](462_22317.json) · 노드30/인스턴스10 | [CrewJoinGuestPreview dark](../properties/captures/CrewJoinGuestPreview-dark-top.png)<br>[CrewJoinGuestPreview dark](../properties/captures/CrewJoinGuestPreview-dark-end.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 471:22303 Pack - G. 가는 길 · 지도 앱 없음 (S11) | [JSON](471_22303.json) · 노드12/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 471:22378 Pack - H. 준비물 · 전부 체크함 (S12) | [JSON](471_22378.json) · 노드29/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 471:22516 Pack - G. 가는 길 · 지도 앱 없음 (S11) (Dark) | [JSON](471_22516.json) · 노드12/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 471:22528 Pack - H. 준비물 · 전부 체크함 (S12) (Dark) | [JSON](471_22528.json) · 노드29/인스턴스22 | 없음 | 동일 상태 실행 증거 없음 |
| 474:22617 More 마이 - B. 로그아웃 (팩 2개) | [JSON](474_22617.json) · 노드22/인스턴스9 | [ProfileGuestLoadedPreview light](../properties/reused/ProfilePreviews-ProfileGuestLoadedPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 474:22754 More 마이 - C. 받은 팩 없음 (로그인) | [JSON](474_22754.json) · 노드23/인스턴스8 | [ProfileSignedInEmptyPreview light](../properties/reused/ProfilePreviews-ProfileSignedInEmptyPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 474:22824 More 마이 - B. 로그아웃 (팩 2개) (Dark) | [JSON](474_22824.json) · 노드22/인스턴스9 | [ProfileGuestLoadedPreview dark](../properties/reused/ProfilePreviews-ProfileGuestLoadedPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 474:22873 More 마이 - C. 받은 팩 없음 (로그인) (Dark) | [JSON](474_22873.json) · 노드23/인스턴스8 | [ProfileSignedInEmptyPreview dark](../properties/reused/ProfilePreviews-ProfileSignedInEmptyPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 601:23327 S14 - A. 로그인 (첫 진입) · 케이스 1 | [JSON](601_23327.json) · 노드26/인스턴스5 | 없음 | 동일 상태 실행 증거 없음 |
| 601:23399 S14 - B. 가입 정보 · 케이스 1 | [JSON](601_23399.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 601:23458 S14 - C. 기수 여부 · 케이스 1 | [JSON](601_23458.json) · 노드26/인스턴스8 | [BearerRoleChoicePreview light](../properties/reused/BearerRegisterPreviews-BearerRoleChoicePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 601:23561 S14 - A. 로그인 (첫 진입) · 케이스 1 (Dark) | [JSON](601_23561.json) · 노드26/인스턴스5 | 없음 | 동일 상태 실행 증거 없음 |
| 601:23603 S14 - B. 가입 정보 · 케이스 1 (Dark) | [JSON](601_23603.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 601:23662 S14 - C. 기수 여부 · 케이스 1 (Dark) | [JSON](601_23662.json) · 노드26/인스턴스8 | [BearerRoleChoicePreview dark](../properties/reused/BearerRegisterPreviews-BearerRoleChoicePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 604:23566 S14 - D1. 깃발 프로필 등록 · 케이스 1 바로 로그인 | [JSON](604_23566.json) · 노드48/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 604:23684 S14 - D1. 깃발 프로필 등록 · 케이스 1 바로 로그인 (Dark) | [JSON](604_23684.json) · 노드48/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 618:23664 S13 - 0. 설정 홈 (로그인) | [JSON](618_23664.json) · 노드36/인스턴스11 | [SettingsHomeSignedInPreview light](../properties/reused/SettingsHomePreviews-SettingsHomeSignedInPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 618:23810 S13 - 0. 설정 홈 (로그인) (Dark) | [JSON](618_23810.json) · 노드36/인스턴스11 | [SettingsHomeSignedInPreview dark](../properties/reused/SettingsHomePreviews-SettingsHomeSignedInPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 618:23956 More 마이 - D. 기수 (내 깃발 · 팩 2개) | [JSON](618_23956.json) · 노드34/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 618:24044 More 마이 - D. 기수 (내 깃발 · 팩 2개) (Dark) | [JSON](618_24044.json) · 노드34/인스턴스10 | 없음 | 동일 상태 실행 증거 없음 |
| 622:23769 S14 - E1. 저장 완료 + 팩 받기 · 케이스 1 | [JSON](622_23769.json) · 노드12/인스턴스6 | [BearerRegisterDoneWithPackPreview light](../properties/reused/BearerRegisterPreviews-BearerRegisterDoneWithPackPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 622:23815 S14 - L2. 로그인 시트 · 케이스 2 나중에 로그인 | [JSON](622_23815.json) · 노드41/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 622:23856 S14 - B2. 가입 정보 · 케이스 2 | [JSON](622_23856.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 622:23873 S14 - C2. 기수 여부 · 케이스 2 | [JSON](622_23873.json) · 노드26/인스턴스8 | [BearerRoleChoicePreview light](../properties/reused/BearerRegisterPreviews-BearerRoleChoicePreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 622:23899 S14 - D2. 깃발 프로필 등록 · 케이스 2 나중에 로그인 | [JSON](622_23899.json) · 노드51/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 622:23947 S14 - E2. 저장 완료 · 케이스 2 | [JSON](622_23947.json) · 노드12/인스턴스6 | [BearerRegisterDoneWithoutPackPreview light](../properties/reused/BearerRegisterPreviews-BearerRegisterDoneWithoutPackPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 622:24044 S14 - E1. 저장 완료 + 팩 받기 · 케이스 1 (Dark) | [JSON](622_24044.json) · 노드12/인스턴스6 | [BearerRegisterDoneWithPackPreview dark](../properties/reused/BearerRegisterPreviews-BearerRegisterDoneWithPackPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 622:24090 S14 - L2. 로그인 시트 · 케이스 2 나중에 로그인 (Dark) | [JSON](622_24090.json) · 노드41/인스턴스20 | 없음 | 동일 상태 실행 증거 없음 |
| 622:24131 S14 - B2. 가입 정보 · 케이스 2 (Dark) | [JSON](622_24131.json) · 노드17/인스턴스9 | 없음 | 동일 상태 실행 증거 없음 |
| 622:24148 S14 - C2. 기수 여부 · 케이스 2 (Dark) | [JSON](622_24148.json) · 노드26/인스턴스8 | [BearerRoleChoicePreview dark](../properties/reused/BearerRegisterPreviews-BearerRoleChoicePreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 622:24174 S14 - D2. 깃발 프로필 등록 · 케이스 2 나중에 로그인 (Dark) | [JSON](622_24174.json) · 노드51/인스턴스27 | 없음 | 동일 상태 실행 증거 없음 |
| 622:24222 S14 - E2. 저장 완료 · 케이스 2 (Dark) | [JSON](622_24222.json) · 노드12/인스턴스6 | [BearerRegisterDoneWithoutPackPreview dark](../properties/reused/BearerRegisterPreviews-BearerRegisterDoneWithoutPackPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 638:24510 S13 - 0B. 설정 홈 · 로그아웃 | [JSON](638_24510.json) · 노드31/인스턴스10 | [SettingsHomeGuestPreview light](../properties/reused/SettingsHomePreviews-SettingsHomeGuestPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 638:24564 S13 - 0B. 설정 홈 · 로그아웃 (Dark) | [JSON](638_24564.json) · 노드31/인스턴스10 | [SettingsHomeGuestPreview dark](../properties/reused/SettingsHomePreviews-SettingsHomeGuestPreview-dark-recheck.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 638:24747 More 마이 - E. 기수 모드 끄기 확인 | [JSON](638_24747.json) · 노드36/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 638:24794 More 마이 - E. 기수 모드 끄기 확인 (Dark) | [JSON](638_24794.json) · 노드36/인스턴스11 | 없음 | 동일 상태 실행 증거 없음 |
| 645:24720 S10 - F. 프로필 수정 (마이에서) | [JSON](645_24720.json) · 노드50/인스턴스27 | [BearerProfileEditPreview light](../properties/reused/BearerProfilePreviews-BearerProfileEditPreview-light.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 645:24849 S10 - F. 프로필 수정 (마이에서) (Dark) | [JSON](645_24849.json) · 노드50/인스턴스27 | [BearerProfileEditPreview dark](../properties/reused/BearerProfilePreviews-BearerProfileEditPreview-dark.png) | 캡처 후보 있음 · 속성/픽셀 완전대조 미완료 |
| 664:24858 Lock Widget - A. 밝은 단색 | [JSON](664_24858.json) · 노드30/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 664:24905 Lock Widget - B. 밝은 사진 · 파스텔 | [JSON](664_24905.json) · 노드30/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 664:24952 Lock Widget - C. 밝고 어두운 경계 · 긴 이름 | [JSON](664_24952.json) · 노드37/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 664:25007 Lock Widget - D. 어두운 기본 | [JSON](664_25007.json) · 노드30/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
| 664:25054 Lock Widget - E. 사용자 틴트 (핑크) | [JSON](664_25054.json) · 노드30/인스턴스4 | 없음 | 동일 상태 실행 증거 없음 |
