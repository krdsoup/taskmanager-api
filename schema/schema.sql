-- ============================================
-- TaskManager Database Schema
-- MySQL 8.x
-- ============================================

CREATE DATABASE IF NOT EXISTS taskmanager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taskmanager;

-- ============================================
-- 1. 사용자 테이블
-- ============================================
CREATE TABLE tb_user (
    user_id       BIGINT       NOT NULL AUTO_INCREMENT,
    login_id      VARCHAR(50)  NOT NULL COMMENT '로그인 ID',
    password      VARCHAR(255) NOT NULL COMMENT 'BCrypt 해시',
    user_name     VARCHAR(100) NOT NULL COMMENT '표시 이름',
    email         VARCHAR(200) NULL COMMENT '이메일',
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'ADMIN, USER',
    use_yn        CHAR(1)      NOT NULL DEFAULT 'Y',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_user_login_id (login_id)
) ENGINE=InnoDB COMMENT='사용자';

-- ============================================
-- 2. 프로젝트 테이블
-- ============================================
CREATE TABLE tb_project (
    project_id    BIGINT       NOT NULL AUTO_INCREMENT,
    project_key   VARCHAR(10)  NOT NULL COMMENT '프로젝트 키 (예: TM, DEV)',
    project_name  VARCHAR(200) NOT NULL COMMENT '프로젝트명',
    description   TEXT         NULL COMMENT '프로젝트 설명',
    owner_id      BIGINT       NOT NULL COMMENT '프로젝트 소유자 (tb_user.user_id)',
    use_yn        CHAR(1)      NOT NULL DEFAULT 'Y',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id),
    UNIQUE KEY uk_project_key (project_key),
    KEY idx_project_owner (owner_id),
    CONSTRAINT fk_project_owner FOREIGN KEY (owner_id) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='프로젝트';

-- ============================================
-- 3. 프로젝트 멤버 테이블
-- ============================================
CREATE TABLE tb_project_member (
    member_id     BIGINT       NOT NULL AUTO_INCREMENT,
    project_id    BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'MEMBER' COMMENT 'ADMIN, MEMBER',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id),
    UNIQUE KEY uk_project_member (project_id, user_id),
    KEY idx_member_user (user_id),
    CONSTRAINT fk_pm_project FOREIGN KEY (project_id) REFERENCES tb_project (project_id),
    CONSTRAINT fk_pm_user FOREIGN KEY (user_id) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='프로젝트 멤버';

-- ============================================
-- 4. 태스크(이슈) 테이블
-- ============================================
CREATE TABLE tb_task (
    task_id       BIGINT       NOT NULL AUTO_INCREMENT,
    project_id    BIGINT       NOT NULL,
    task_key      VARCHAR(20)  NOT NULL COMMENT '이슈 키 (예: TM-1, TM-2)',
    title         VARCHAR(500) NOT NULL COMMENT '태스크 제목',
    description   TEXT         NULL COMMENT '태스크 설명',
    task_type     VARCHAR(20)  NOT NULL DEFAULT 'TASK' COMMENT 'TASK, BUG, FEATURE, IMPROVEMENT',
    status        VARCHAR(20)  NOT NULL DEFAULT 'TODO' COMMENT 'TODO, IN_PROGRESS, IN_REVIEW, DONE',
    priority      VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM' COMMENT 'LOW, MEDIUM, HIGH, CRITICAL',
    assignee_id   BIGINT       NULL COMMENT '담당자 (tb_user.user_id)',
    reporter_id   BIGINT       NOT NULL COMMENT '보고자 (tb_user.user_id)',
    due_date      DATE         NULL COMMENT '마감일',
    sort_order    INT          NOT NULL DEFAULT 0 COMMENT '칸반 보드 내 정렬 순서',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (task_id),
    UNIQUE KEY uk_task_key (task_key),
    KEY idx_task_project (project_id),
    KEY idx_task_status (project_id, status),
    KEY idx_task_assignee (assignee_id),
    KEY idx_task_reporter (reporter_id),
    CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES tb_project (project_id),
    CONSTRAINT fk_task_assignee FOREIGN KEY (assignee_id) REFERENCES tb_user (user_id),
    CONSTRAINT fk_task_reporter FOREIGN KEY (reporter_id) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='태스크(이슈)';

-- ============================================
-- 5. 댓글 테이블
-- ============================================
CREATE TABLE tb_comment (
    comment_id    BIGINT       NOT NULL AUTO_INCREMENT,
    task_id       BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL COMMENT '작성자',
    content       TEXT         NOT NULL COMMENT '댓글 내용',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (comment_id),
    KEY idx_comment_task (task_id),
    CONSTRAINT fk_comment_task FOREIGN KEY (task_id) REFERENCES tb_task (task_id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='댓글';

-- ============================================
-- 6. 태스크 시퀀스 테이블 (프로젝트별 태스크 번호 채번)
-- ============================================
CREATE TABLE tb_task_sequence (
    project_id    BIGINT       NOT NULL,
    next_val      INT          NOT NULL DEFAULT 1,
    PRIMARY KEY (project_id),
    CONSTRAINT fk_seq_project FOREIGN KEY (project_id) REFERENCES tb_project (project_id)
) ENGINE=InnoDB COMMENT='프로젝트별 태스크 번호 시퀀스';

-- ============================================
-- 7. 알림 테이블
-- ============================================
CREATE TABLE tb_notification (
    notification_id  BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL COMMENT '알림 받는 사용자',
    type             VARCHAR(30)  NOT NULL COMMENT 'PROJECT_INVITE, TASK_ASSIGN 등',
    title            VARCHAR(200) NOT NULL,
    message          TEXT         NULL,
    reference_id     BIGINT       NULL COMMENT '관련 엔티티 ID (project_id 등)',
    is_read          CHAR(1)      NOT NULL DEFAULT 'N',
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    KEY idx_notification_user (user_id, is_read),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='알림';

-- ============================================
-- 초기 데이터: 관리자 계정
-- password: admin123 (BCrypt)
-- ============================================
INSERT INTO tb_user (login_id, password, user_name, email, role)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6CQARJFMnOJxHFEB8YT5Kz7S2', '관리자', 'admin@taskmanager.local', 'ADMIN');
