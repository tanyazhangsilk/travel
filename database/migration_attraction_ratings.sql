-- 景区评分表：用户对景点的评分
USE travel_website;

CREATE TABLE IF NOT EXISTS attraction_ratings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    score DECIMAL(2,1) NOT NULL COMMENT '评分 1-5',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_attraction (user_id, attraction_id),
    INDEX idx_attraction_id (attraction_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区评分表';
