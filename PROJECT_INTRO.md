# SecurityPractice 프로젝트 소개서

## 1. 프로젝트 개요
- 프로젝트명: `SecurityPractice`
- 목적: Spring Security + JWT 기반 인증/인가 구조를 실무형으로 학습하고, 초기 서비스 배포가 가능한 수준의 인증 베이스를 구축
- 핵심 기능:
  - 회원가입
  - 로그인(Access Token 발급)
  - Refresh Token 기반 Access Token 재발급
  - 로그아웃(Refresh Token 무효화)

## 2. 기술 스택
- 백엔드
  - Java 17
  - Spring Boot
  - Spring Security
  - Spring Data JPA
  - MySQL
  - JWT (jjwt)
- 프론트엔드
  - React (CRA)
  - Fetch API 기반 통신
  - Reducer 기반 인증 상태 관리

## 3. 아키텍처 요약
### 백엔드
- `config`: 보안 필터체인, CORS, 인증 정책
- `filter`: JWT 검증 필터
- `handler`: 로그인 성공/실패 처리
- `controller`: 인증 API(`signup/login/refresh/logout`)
- `service`: 회원가입, 사용자 조회, Refresh Token 저장/검증/회전
- `repository`: 회원 및 Refresh Token 데이터 접근
- `exception`: 공통 예외 응답 처리

### 프론트엔드
- `api`: 인증 API 모듈
- `slice`: 인증 상태 리듀서
- `store.js`: 인증 초기화/로그인/로그아웃/재발급 액션 오케스트레이션
- `pages/components`: 로그인/인증 후 화면 분리

## 4. 인증/보안 설계
- Access Token:
  - 로그인 또는 재발급 API 응답으로 전달
  - 프론트 메모리 상태에서만 관리(로컬스토리지 미저장)
- Refresh Token:
  - `HttpOnly` 쿠키로 저장
  - `Secure`, `SameSite` 설정 지원
  - 서버 DB에 JTI 저장 후 검증/회전/삭제 처리
- 보안 처리:
  - 비밀번호 BCrypt 해시 저장
  - JWT 타입(access/refresh) 검증
  - 예외 응답 포맷 통일

## 5. 현재 구현 상태 진단
### 백엔드
- 판단: 초기 실서비스 배포 가능한 구조
- 근거:
  - 인증 흐름이 계층별로 분리되어 유지보수 용이
  - Refresh Token DB 저장으로 서버 재기동/다중 인스턴스 확장에 유리
  - 보안 쿠키 및 JWT 검증 흐름이 명확
- 보완 권장:
  - Flyway/Liquibase 도입
  - 로그인 실패 레이트리밋/탐지 로직 추가
  - 통합 테스트 및 보안 테스트 확장

### 프론트엔드
- 판단: 백엔드 인증 구조와 정합성 확보
- 근거:
  - 앱 시작 시 refresh 호출로 세션 복원
  - 토큰 영속 저장 제거로 XSS 노출면 축소
  - 인증 상태와 UI 흐름이 분리되어 확장 용이
- 보완 권장:
  - 라우팅 기반 Protected Route 확장
  - 공통 에러 UX 및 사용자 피드백 개선

## 6. MySQL 연동 정보
- DBMS: MySQL
- DB 이름: `securityPractice`
- 계정: `root`
- 비밀번호: `1234`
- 적용 위치:
  - 런타임: `securityPractice/src/main/resources/application.properties`
  - 테스트: `securityPractice/src/test/resources/application.properties`

## 7. 실행 방법
### 백엔드
1. MySQL에서 `securityPractice` DB 생성
2. `securityPractice` 디렉터리에서 실행:
   - Windows: `gradlew.bat bootRun`
   - Mac/Linux: `./gradlew bootRun`

### 프론트엔드
1. `frontend/security` 디렉터리로 이동
2. `npm install`
3. `npm start`

## 8. 비고
- 테스트 설정도 MySQL로 변경되어, 테스트 실행 시 로컬 MySQL 기동이 필요합니다.
