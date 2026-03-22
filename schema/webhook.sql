-- ============================================
-- 8. 웹훅 설정 테이블
-- ============================================
CREATE TABLE tb_webhook (
    webhook_id    BIGINT       NOT NULL AUTO_INCREMENT,
    project_id    BIGINT       NOT NULL COMMENT '프로젝트 ID',
    name          VARCHAR(100) NOT NULL COMMENT '웹훅 이름',
    url           VARCHAR(500) NOT NULL COMMENT '웹훅 URL',
    secret        VARCHAR(255) NULL COMMENT '서명 검증용 시크릿 키',
    events        VARCHAR(500) NOT NULL COMMENT '구독 이벤트 (쉼표 구분: TASK_CREATED,TASK_UPDATED,...)',
    active        CHAR(1)      NOT NULL DEFAULT 'Y' COMMENT '활성 여부',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (webhook_id),
    KEY idx_webhook_project (project_id),
    CONSTRAINT fk_webhook_project FOREIGN KEY (project_id) REFERENCES tb_project (project_id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='웹훅 설정';

-- 지원 이벤트 유형:
-- TASK_CREATED       : 태스크 생성
-- TASK_UPDATED       : 태스크 수정
-- TASK_STATUS_CHANGED: 태스크 상태 변경
-- TASK_DELETED       : 태스크 삭제
-- COMMENT_ADDED      : 댓글 추가
-- MEMBER_ADDED       : 멤버 추가
-- MEMBER_REMOVED     : 멤버 제거
