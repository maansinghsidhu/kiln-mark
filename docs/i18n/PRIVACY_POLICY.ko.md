# 개인정보 처리방침 — KilnMark (`com.northfield.kilnmark`)

**시행일:** 2026년 12월 28일  
**발행자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** support@northfieldsoftware.co.uk  
**웹 참조:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. 오프라인 우선 아키텍처
KilnMark의 핵심 은 시금 탐색기, 영국 등록 다이아몬드 해독기, 도자기 백스탬프 매처, 도금 가드, 플립 수익 계산기 및 로컬 Room 데이터베이스는 로그인이나 인터넷 연결 없이 기기에서 100% 오프라인으로 실행됩니다.

## 2. 카메라 및 사진 접근 권한
- **카메라 (`android.permission.CAMERA`) 및 안드로이드 사진 피커:** 홀마크 또는 백스탬프의 매크로 사진을 명시적으로 촬영하거나 선택하여 로컬 발견품 기록에 첨부하거나 선택적 AI 매크로 해독을 실행할 때만 사용됩니다.
- 로컬 원장에 저장된 사진은 사용자가 명시적으로 내보내거나 공유하지 않는 한 기기에 유지됩니다.

## 3. 선택적 Pro 서비스 (Firebase AI 로직 및 클라우드 동기화)
- **Gemini 2.5 Flash 매크로 해독 (Pro):** 온라인 상태에서 실시간 AI 매크로 해독을 실행할 때, 선택한 매크로 이미지와 선택적 텍스트 단서만 마크 해독을 위해 Firebase AI Logic을 통해 전송됩니다. 이미지는 제3자 광고에 판매되거나 사용되지 않습니다.
- **선택적 Google 로그인 및 Cloud Firestore 볼트 (Pro):** 계정 로그인은 설정에서 엄격하게 선택 사항입니다. 활성화하면 저장한 발견품, 제조사 관심 목록 및 유산 로트가 테넌트가 격리된 Cloud Firestore 데이터베이스(`kiln-mark`)의 인증된 사용자 ID(`/users/{uid}/...`) 아래에만 동기화됩니다.
- **Google Play 결제:** 구독 및 평생 잠금 해제는 Google Play에서 직접 처리합니다. KilnMark는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 4. 데이터 삭제 및 내보내기
CSV, 일반 텍스트, PDF(Pro) 또는 JSON 백업을 통해 언제든지 전체 로컬 원장을 내보내거나, 앱에서 개별 레코드를 삭제하거나, `support@northfieldsoftware.co.uk`으로 연락하여 선택적 클라우드 동기화 레코드의 삭제를 요청할 수 있습니다.
