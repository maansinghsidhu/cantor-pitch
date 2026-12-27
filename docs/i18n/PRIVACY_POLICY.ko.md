# 개인정보 처리방침 — CantorPitch

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**연락처:** maanindersinghsidhu@gmail.com  

## 1. 로컬 우선 오디오 처리
CantorPitch는 피치 랩 내부에서 **라이브 마이크** 모드를 활성화할 때만 Android의 `RECORD_AUDIO` 권한을 사용합니다. 오디오 버퍼는 YIN 피치 및 비브라토 계산을 위해 기기의 휘발성 메모리 내에서 엄격하게 처리됩니다. **원본 마이크 오디오는 클라우드 스토리지에 기록되거나 판매되거나 제3자에게 전송되지 않습니다.**

## 2. 로컬 데이터 저장
저장된 연습 테イク, 보컬 음역 프로필 및 튜닝 설정은 Room 및 Jetpack DataStore를 사용하여 기기에 로컬로 저장됩니다. 언제든지 테이크를 내보내거나 삭제할 수 있습니다.

## 3. 선택적 클라우드 동기화 및 AI 보컬 코치 (Pro)
- **Google 로그인 및 Cloud Firestore:** 엄격한 선택 사항입니다. Google Credential Manager를 통해 로그인하기로 선택하면 프로필, 연습 테이크 및 스튜디오 설정이 당사의 멀티테넌트 Firebase Authentication 및 지정된 Cloud Firestore 볼트(`cantor-pitch`) 내의 소유자 전용 계정에 동기화됩니다.
- **Firebase AI Logic (`gemini-2.5-flash`):** AI 웜업 진단을 요청하면 5분짜리 드릴을 생성하기 위해 구조화된 수치 텔레메트리 요약(음이름, 센트 안정성 백분율, 비브라토 속도/폭, 분류된 파흐)만 전송됩니다. 원본 오디오는 전송되지 않습니다.
- **Google Play Billing:** 구독 및 평생 소장 구매는 Google Play에서 직접 처리합니다. Northfield Software LTD는 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 4. 데이터 삭제 및 연락처
로그아웃, 앱 내 로컬 테イク 삭제, 또는 `maanindersinghsidhu@gmail.com`으로 연락하여 클라우드 동기화된 레코드의 삭제를 요청할 수 있습니다.
