# DTSolution - 로그인/로그아웃 인증 시스템

Spring Boot + MySQL + Bootstrap 기반 세션 인증 시스템

---

## 기술 스택

| 분류 | 기술 |
|---|---|
| Backend | Spring Boot 3.2.5 |
| 인증/보안 | Spring Security 6 |
| ORM | Spring Data JPA (Hibernate) |
| Frontend | Thymeleaf + Bootstrap 5.3 |
| Database | MySQL 8.x |
| 인증 방식 | Session 기반 (Form Login) |
| 비밀번호 암호화 | BCrypt |
| 코드 간소화 | Lombok |

---

## 프로젝트 구조 (MVC 패턴)

```
src/main/java/com/dtsolution/auth/
│
├── AuthApplication.java                  ← 애플리케이션 진입점
│
├── config/
│   ├── SecurityConfig.java               ← Spring Security 설정
│   │                                        (인증/인가 정책, 세션 관리)
│   ├── LoginSuccessHandler.java          ← 로그인 성공 처리
│   │                                        (last_login_at 업데이트, 세션 이력 저장)
│   └── LogoutSuccessHandler.java         ← 로그아웃 성공 처리
│                                            (세션 이력에 logout_at 기록)
│
├── controller/
│   └── AuthController.java               ← 화면 요청 처리 (C)
│                                            GET/POST: /, /login, /register, /home, /logout-complete
│
├── model/
│   ├── User.java                         ← 사용자 엔티티 (M)
│   └── UserSession.java                  ← 세션 이력 엔티티 (M)
│
├── repository/
│   ├── UserRepository.java               ← users 테이블 접근
│   └── UserSessionRepository.java        ← user_sessions 테이블 접근
│
└── service/
    ├── UserService.java                  ← 회원가입 비즈니스 로직
    └── UserDetailsServiceImpl.java       ← Spring Security 사용자 인증 연동

src/main/resources/
├── application.properties               ← DB 연결 및 서버 설정
└── templates/                           ← Thymeleaf HTML 템플릿 (V)
    ├── login.html                        ← 로그인 화면
    ├── logout.html                       ← 로그아웃 완료 화면 (5초 후 자동 이동)
    ├── home.html                         ← 로그인 후 홈 화면
    └── register.html                     ← 회원가입 화면

database/
├── schema.sql                           ← MySQL 테이블 생성 스크립트
└── ERD.md                               ← ERD 문서 (테이블 명세, 관계 정의)
```

---

## 화면 구성

| URL | 화면 | 접근 권한 |
|---|---|---|
| `/login` | 로그인 화면 | 누구나 |
| `/register` | 회원가입 화면 | 누구나 |
| `/home` | 홈 화면 | 로그인 사용자만 |
| `/logout-complete` | 로그아웃 완료 화면 | 누구나 |

---

## 인증 흐름

```
[로그인]
사용자 입력 → Spring Security 인증 필터
→ UserDetailsServiceImpl.loadUserByUsername()   ← DB에서 사용자 조회
→ BCrypt 비밀번호 검증
→ 성공: LoginSuccessHandler
         ├── users.last_login_at 업데이트
         ├── user_sessions INSERT (session_token, ip, user_agent, login_at)
         └── /home 리다이렉트
→ 실패: /login?error=true (에러 메시지 표시)

[로그아웃]
로그아웃 버튼 클릭 → POST /logout
→ LogoutSuccessHandler
   ├── user_sessions UPDATE (logout_at 기록, active = false)
   ├── 서버 세션 무효화 (invalidateHttpSession)
   ├── JSESSIONID 쿠키 삭제
   └── /logout-complete 리다이렉트 (5초 후 /login 자동 이동)
```

---

## 보안 설계

| 항목 | 적용 내용 |
|---|---|
| 비밀번호 | BCrypt(strength=10) 단방향 암호화 |
| 세션 | JSESSIONID 쿠키 기반, 로그아웃 시 서버+쿠키 동시 삭제 |
| 동시 로그인 | 최대 1개 세션만 허용 (`maximumSessions(1)`) |
| 세션 만료 | 30분 비활동 시 자동 만료 |
| CSRF | Spring Security 기본 CSRF 보호 적용 |
| 계정 비활성화 | `is_active = false` 계정은 로그인 차단 |

---

## 실행 방법

### 1단계 - MySQL 데이터베이스 생성
MySQL Workbench에서 `database/schema.sql` 파일 열고 전체 실행 (`Ctrl+Shift+Enter`)

### 2단계 - DB 비밀번호 설정
`src/main/resources/application.properties` 수정:
```properties
spring.datasource.password=본인_MySQL_비밀번호
```

### 3단계 - 앱 실행
Cursor IDE에서 `AuthApplication.java` 열고 ▶ Run 클릭

### 4단계 - 브라우저 접속
```
http://localhost:8080/register   ← 회원가입 먼저
http://localhost:8080/login      ← 로그인
```

---

## 세션 이력 확인 (MySQL Workbench)

```sql
USE dtsolution_db;

-- 로그인/로그아웃 이력 조회
SELECT
    u.username,
    s.ip_address,
    s.login_at,
    s.logout_at,
    s.active
FROM user_sessions s
JOIN users u ON s.user_id = u.id
ORDER BY s.login_at DESC;
```
