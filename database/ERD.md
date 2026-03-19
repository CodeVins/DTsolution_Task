# DTSolution ERD (Entity Relationship Diagram)

## 데이터베이스: `dtsolution_db` (MySQL 8.x)

---

## ERD 다이어그램

```
┌──────────────────────────────────────────┐
│                  users                    │
├──────────────────────────────────────────┤
│ PK  id             BIGINT  AUTO_INCREMENT │
│     username       VARCHAR(50)  NOT NULL  │  ← UNIQUE
│     email          VARCHAR(100) NOT NULL  │  ← UNIQUE
│     password       VARCHAR(255) NOT NULL  │  ← BCrypt 암호화
│     role           ENUM('USER','ADMIN')   │
│     is_active      TINYINT(1)  DEFAULT 1  │
│     created_at     DATETIME    NOT NULL   │
│     last_login_at  DATETIME    NULL       │
└───────────────────┬──────────────────────┘
                    │ 1
                    │
                    │ N
┌───────────────────┴──────────────────────┐
│              user_sessions                │
├──────────────────────────────────────────┤
│ PK  id             BIGINT  AUTO_INCREMENT │
│ FK  user_id        BIGINT  NOT NULL       │  → users.id
│     session_token  VARCHAR(255) NOT NULL  │  ← UNIQUE
│     ip_address     VARCHAR(45)  NULL      │
│     user_agent     VARCHAR(500) NULL      │
│     login_at       DATETIME    NOT NULL   │
│     logout_at      DATETIME    NULL       │
│     is_active      TINYINT(1)  DEFAULT 1  │
└──────────────────────────────────────────┘
```

**관계**: `users` 1 ─── N `user_sessions`
- 한 명의 사용자는 여러 번 로그인/로그아웃 이력을 가질 수 있음
- `user_sessions.user_id` → `users.id` (FK, CASCADE DELETE)

---

## 테이블 명세

### users (사용자 계정)

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 사용자 고유 ID |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 로그인 아이디 |
| email | VARCHAR(100) | NOT NULL, UNIQUE | 이메일 주소 |
| password | VARCHAR(255) | NOT NULL | BCrypt 암호화 비밀번호 |
| role | ENUM | NOT NULL, DEFAULT 'USER' | 권한 (USER / ADMIN) |
| is_active | TINYINT(1) | NOT NULL, DEFAULT 1 | 계정 활성화 여부 |
| created_at | DATETIME | NOT NULL | 계정 생성일시 |
| last_login_at | DATETIME | NULL | 마지막 로그인 일시 |

### user_sessions (세션 이력)

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 세션 고유 ID |
| user_id | BIGINT | FK → users.id | 사용자 참조 |
| session_token | VARCHAR(255) | NOT NULL, UNIQUE | Spring Security 세션 ID |
| ip_address | VARCHAR(45) | NULL | 접속 IP (IPv6 포함) |
| user_agent | VARCHAR(500) | NULL | 브라우저 정보 |
| login_at | DATETIME | NOT NULL | 로그인 일시 |
| logout_at | DATETIME | NULL | 로그아웃 일시 |
| is_active | TINYINT(1) | NOT NULL, DEFAULT 1 | 세션 활성 여부 |

---

## 인덱스 설계

| 테이블 | 인덱스명 | 컬럼 | 종류 |
|---|---|---|---|
| users | PRIMARY | id | PK |
| users | uk_users_username | username | UNIQUE |
| users | uk_users_email | email | UNIQUE |
| users | idx_users_role | role | INDEX |
| user_sessions | PRIMARY | id | PK |
| user_sessions | uk_session_token | session_token | UNIQUE |
| user_sessions | idx_sessions_user_id | user_id | INDEX (FK) |

---

## 보안 설계 포인트

- **비밀번호**: BCrypt(strength=10) 단방향 암호화 → 원문 복구 불가
- **세션**: JSESSIONID 쿠키 기반, 로그아웃 시 서버 세션 + 쿠키 동시 삭제
- **동시 로그인**: 최대 1개 세션만 허용 (Spring Security `maximumSessions(1)`)
- **세션 만료**: 30분 비활동 시 자동 만료
