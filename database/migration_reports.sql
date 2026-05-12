-- 举报表
CREATE TABLE IF NOT EXISTS reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL COMMENT '举报人ID',
    source_type VARCHAR(20) NOT NULL COMMENT '来源：attraction-景点评论, forum-论坛回复',
    source_id BIGINT NOT NULL COMMENT '评论/回复ID',
    reason TEXT COMMENT '举报理由',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待处理, processed-已处理(删除评论), rejected-已驳回',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    process_time DATETIME COMMENT '处理时间',
    process_note VARCHAR(500) COMMENT '处理备注',
    INDEX idx_reporter (reporter_id),
    INDEX idx_source (source_type, source_id),
    INDEX idx_status (status),
    FOREIGN KEY (reporter_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';
