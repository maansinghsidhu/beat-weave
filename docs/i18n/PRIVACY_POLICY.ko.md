# 개인정보 처리방침 — BeatWeave

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**애플리케이션:** BeatWeave (`com.northfield.beatweave`)  
**지원 연락처:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. 오프라인 우선 아키텍처 및 강제 계정 없음
BeatWeave는 기본적으로 **100% 오프라인**으로 작동하도록 설계되었습니다. 소설, 블레이크 스나이더 비트 카드, 캐릭터 관계 그래프, 워드 스프린트 타이머 및 쓰기 연속 기록은 기기의 온디바이스 Room SQLite 데이터베이스 및 Jetpack DataStore 기본 설정에 로컬로 저장됩니다. BeatWeave는 **필수 계정 생성이 필요하지 않으며** **타사 광고가 전혀 없습니다**.

## 2. 권한 정책
BeatWeave는 **민감한 런타임 권한을 전혀 요청하지 않습니다** (위치, 마이크, 연락처 또는 영구 저장소 권한 없음). 실제 색인 카드를 스캔하거나 원고 파일을 가져오고 내보내도록 선택할 때, BeatWeave는 권한이 필요 없는 시스템 사진 선택기(`PickVisualMedia`) 및 스토리지 액세스 프레임워크(`OpenDocument` / `FileProvider`)를 사용하여 명시적으로 선택한 정확한 파일 또는 이미지에만 액세스합니다.

## 3. 선택적 Google 로그인 및 클라우드 동기화 (Pro)
**Studio Vault**에서 선택적으로 Google로 로그인하는 경우, BeatWeave는 Google Credential Manager 및 Firebase Authentication(Identity Platform 테넌트 `beat-weave-kc2dx`)을 사용하여 계정을 인증하고 스토리 레코드(`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, 기본 설정 및 AI 감사 요약)를 개인 사용자 경로 `/users/{uid}/` 아래의 테넌트 격리형 Cloud Firestore 데이터베이스(`beat-weave`)에 동기화합니다. 언제든지 로그아웃하거나 오프라인으로 계속 사용할 수 있습니다.

## 4. 선택적 Gemini 2.5 Flash 연속성 감사자 (Pro)
**Run Beat-Gap Audit** 또는 **Scan Index Card**를 명시적으로 실행하면, BeatWeave는 연속성 진단을 반환하거나 카드를 텍스트로 변환할 목적으로만 현재 비트 시트 JSON 또는 선택한 색인 카드 이미지를 Google의 Firebase AI Logic(`gemini-2.5-flash`)으로 전송합니다. 오프라인 상태이거나 구성되지 않은 경우, BeatWeave는 데이터를 전송하지 않고 기기에서 결정론적 로컬 구조 진단을 실행합니다.

## 5. Google Play 결제
선택적 구독(`beatweave_pro_monthly`, `beatweave_pro_yearly`) 및 평생 잠금 해제(`beatweave_pro_lifetime`)는 Google Play 결제를 통해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 6. 데이터 보존 및 삭제
로컬 스토리 데이터는 프로젝트를 삭제하거나 앱을 제거할 때까지 기기에 남아 있습니다. 선택적 클라우드 동기화 Firestore 레코드의 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 문의하세요.
