-- ============================================
-- 체크리스트 아이템 테이블
-- ============================================
CREATE TABLE tb_checklist_item (
    item_id       BIGINT       NOT NULL AUTO_INCREMENT,
    task_id       BIGINT       NOT NULL,
    content       VARCHAR(500) NOT NULL COMMENT '체크리스트 항목 내용',
    checked       CHAR(1)      NOT NULL DEFAULT 'N' COMMENT '완료 여부 (Y/N)',
    sort_order    INT          NOT NULL DEFAULT 0 COMMENT '정렬 순서',
    created_by    BIGINT       NULL COMMENT '작성자',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (item_id),
    KEY idx_checklist_task (task_id),
    CONSTRAINT fk_checklist_task FOREIGN KEY (task_id) REFERENCES tb_task (task_id) ON DELETE CASCADE,
    CONSTRAINT fk_checklist_user FOREIGN KEY (created_by) REFERENCES tb_user (user_id)
) ENGINE=InnoDB COMMENT='체크리스트 항목';
