-- ============================================
-- DTSolution 데이터베이스 스키마
-- DB: MySQL 8.x
-- ============================================

-- 데이터베이스 생성
CREATE DATABASE IF NOT EXISTS dtsolution_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dtsolution_db;

-- ============================================
-- 1. users 테이블 (사용자 계정)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT          NOT NULL AUTO_INCREMENT COMMENT '사용자 고유 ID (PK)',
    username      VARCHAR(50)     NOT NULL                COMMENT '로그인 아이디 (유일)',
    email         VARCHAR(100)    NOT NULL                COMMENT '이메일 주소 (유일)',
    password      VARCHAR(255)    NOT NULL                COMMENT 'BCrypt 암호화된 비밀번호',
    role          ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER' COMMENT '사용자 권한',
    is_active     TINYINT(1)      NOT NULL DEFAULT 1      COMMENT '계정 활성화 여부 (1=활성, 0=비활성)',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '계정 생성일시',
    last_login_at DATETIME        NULL                    COMMENT '마지막 로그인 일시',

    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='사용자 계정 테이블';


-- ============================================
-- 2. user_sessions 테이블 (세션 이력 기록용)
-- ============================================
CREATE TABLE IF NOT EXISTS user_sessions (
    id            BIGINT          NOT NULL AUTO_INCREMENT COMMENT '세션 고유 ID (PK)',
    user_id       BIGINT          NOT NULL                COMMENT '사용자 ID (FK → users.id)',
    session_token VARCHAR(255)    NOT NULL                COMMENT 'Spring Security 세션 ID',
    ip_address    VARCHAR(45)     NULL                    COMMENT '접속 IP (IPv6 포함)',
    user_agent    VARCHAR(500)    NULL                    COMMENT '브라우저 User-Agent',
    login_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '로그인 일시',
    logout_at     DATETIME        NULL                    COMMENT '로그아웃 일시 (NULL=현재 활성)',
    is_active     TINYINT(1)      NOT NULL DEFAULT 1      COMMENT '세션 활성 여부',

    PRIMARY KEY (id),
    UNIQUE KEY uk_session_token (session_token),
    INDEX idx_sessions_user_id (user_id),
    INDEX idx_sessions_is_active (is_active),
    CONSTRAINT fk_sessions_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='사용자 세션 이력 테이블';

