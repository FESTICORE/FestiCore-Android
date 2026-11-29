# .fig 직접 분석 후속

기준 제품 HEAD `fa3dc14`. Figma GUI/로그인 재시도 없이 최신 Downloads 복사본의 canvas를 기존 parser 입력과 바이트 비교하고 재사용했다. Claude 교차검토는 승인된 생략 상태다.

## 추가 성과

- 261프레임 각각의 위치·크기·폰트·간격·색·텍스트·symbolData 참조/오버라이드를 [속성 JSON 및 실행 대응표](properties/MATRIX.md)에 연결했다. 230 Sxx 외 Pack/More/Lock Widget 31개도 포함한다.
- .fig SHA256 `7669295fdbc34cea802d937e1ecb990772d65ecdbb570ca0e54e4e9817b4f575`, canvas SHA256 `73f7aaeba434462cc545df8d0aabcb4891c9224fd931a389487bc0367538c369`, 내장 이미지193개를 확인했다. 내장 이미지는 개별 에셋이며 전체 화면 native raster가 아니다.
- 이전 로컬 캡처100개를 기존 JSON의 SHA256과 대조해 재사용·첨부했다. 기존81장과 합쳐 프레임114개에 상태 후보를 연결했으며 147개는 동일 상태 증거를 아직 연결하지 못했다. 후보114개도 전체 대조 완료가 아니다.
- 기존 Content/State를 재사용한 Preview3개와 실제 에뮬레이터12장(3상태×light/dark×top/end)을 추가했다. 새 API·제품 기능·의존성·Firebase 설정 변경은 없다.

## 상태별 확인과 차이

| 상태 | .fig 속성 근거 | 실행 증거 | 판정 |
|---|---|---|---|
| S01 H 깃발 기능 OFF | [166:3516](properties/166_3516.json)에는 기본 [161:1972](properties/161_1972.json)의 팔로우한 깃발·Active Flag Row가 없음 | [light 끝](properties/captures/LiveBoardFlagsDisabledPreview-light-end.png), [dark 끝](properties/captures/LiveBoardFlagsDisabledPreview-dark-end.png) | 해당 영역 숨김 확인 완료; 원본의 채워진 크루와 fixture 빈 크루는 다름 |
| S01 A2 기수 계정 | [166:2451](properties/166_2451.json)의 상단 구성·기수 상태 | [light](properties/captures/LiveBoardBearerPreview-light-top.png), [dark](properties/captures/LiveBoardBearerPreview-dark-top.png) | 기수 배지 표시 확인; 원본 전체 데이터/동작/탭바는 미대조 |
| S08 E 비로그인 초대 | [461:22270](properties/461_22270.json)에는 Login Sheet 인스턴스393×417 존재 | [light](properties/captures/CrewJoinGuestPreview-light-end.png), [dark](properties/captures/CrewJoinGuestPreview-dark-end.png) | 초대 본문·참여 버튼은 렌더 확인; 로그인 시트 overlay가 fixture에 없어 전체 상태 차이 유지 |
| S10 F 참여 축제 잠김 | [645:24720](properties/645_24720.json)에 잠김 문구 존재 | 기존 프로필 편집 캡처 후보 | 기존 주인 요청 축제 이동 기능 우선; 디자인만 보고 이동을 제거하지 않음 |
| S01 안내 숨기기 | [173:4342](properties/173_4342.json)의 Dialog 인스턴스 참조 | 기존 RESUME의 light/dark | Android 복구 경로 안내 문장과 원본 문구 차이 유지; 참조 컴포넌트 기본 문구만 읽어 임의 삭제하지 않음 |

새 제품 결함으로 확정한 항목은 0개다. fixture의 빈 크루/다른 날짜·이름을 제품 결함으로 오인해 수정하지 않았다. S08의 원본 Login Sheet와 실제 fixture 차이는 명시적으로 남겼다.

## 상태 수와 남은 실행 증거

| 화면군 | 전체 프레임 | 캡처 후보 연결 | 동일 상태 증거 미연결 |
|---|---:|---:|---:|
| Lock Widget | 5 | 0 | 5 |
| More | 10 | 4 | 6 |
| Pack | 16 | 6 | 10 |
| S00 | 12 | 0 | 12 |
| S01 | 32 | 22 | 10 |
| S02 | 14 | 0 | 14 |
| S03 | 14 | 10 | 4 |
| S04 | 12 | 6 | 6 |
| S05 | 22 | 4 | 18 |
| S06 | 20 | 4 | 16 |
| S07 | 18 | 10 | 8 |
| S08 | 10 | 8 | 2 |
| S09 | 10 | 6 | 4 |
| S10 | 12 | 8 | 4 |
| S13 | 24 | 16 | 8 |
| S14 | 24 | 10 | 14 |
| S15 | 6 | 0 | 6 |

구체적인 미연결 상태·ID는 MATRIX의 “동일 상태 실행 증거 없음” 행 전부다. 대표적으로 S00 북마크/예매/검색 결과, S01 종료1시간 전/로그인 시트/새 알림, S04 필터/로그인, S05 위치 오래됨/비공개/신고/팔로우 토스트, S06 일부 존/지도 갱신, S07 혼자/오래된 상태/쿨다운, S08 다른 크루/로그인 시트, S10 중복/사진 업로드, S13 알림/로그아웃 확인, S14 가입·등록 전환과 Lock Widget 변형이 남는다. 이 중 로컬 fixture로 추가 검증 가능한 상태도 있으며 모두 외부 차단으로 돌리지 않는다.

## 검증 범위

Preview 변경 영향으로 verify1회: hooks·boundaries·format·단위 테스트·Stage APK 통과(기존1,528개, 실패/오류/skip0). APK를 설치해 추가12장만 촬영했고 기존238장/81장은 재촬영하지 않았다. 원본·iOS chinook은 읽기만 했으며 firebase-debug.log는 보존했다.

속성 추출261/261 완료, 선택 구조 확인과 실행 후보 연결은 부분 완료, native pixel parity 완료0개다. 원시 텍스트 fontSize나 위치를 최종 렌더 값으로 간주하지 않는다: 컴포넌트 상속·오버라이드·폰트 shaping·화면 크기·Android 시스템 인셋을 완전히 해결하지 않았기 때문이다. 실제 서버 로그인/저장·권한·Firebase 등록/실수신도 이 결과와 분리한다.

재사용·단순화: 기존 decoder의 canvas를 재검증해 원시 노드를 재사용하고, 표 작성에는 Python 표준 라이브러리만 사용했다. 추출 스크립트는 로컬 `/Users/suhwonji/orca/reports/android-fig-properties-20261128/build-matrix.py`에 보존한다. 제품 추상화·신규 SDK·서버 호출은 추가하지 않았다.
