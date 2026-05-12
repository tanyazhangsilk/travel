-- 景点门票表：每个景点可有多种门票类型（成人票、学生票等）
-- 执行前请确保已存在 attractions 表

USE travel_website;

-- 门票表
CREATE TABLE IF NOT EXISTS attraction_tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attraction_id BIGINT NOT NULL COMMENT '关联景点ID',
    name VARCHAR(100) NOT NULL COMMENT '门票名称（如：成人票、学生票）',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '价格',
    original_price DECIMAL(10, 2) DEFAULT NULL COMMENT '原价（划线价）',
    description VARCHAR(500) DEFAULT NULL COMMENT '门票说明',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态：active, inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_attraction_id (attraction_id),
    INDEX idx_status (status),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点门票表';

-- 订单表增加 ticket_id 字段（可选，用于记录具体预订的门票类型）
ALTER TABLE orders ADD COLUMN ticket_id BIGINT DEFAULT NULL COMMENT '门票ID' AFTER attraction_id;
ALTER TABLE orders ADD INDEX idx_ticket_id (ticket_id);

-- 为现有景点初始化默认门票（从 attractions.price 迁移）
INSERT INTO attraction_tickets (attraction_id, name, price, original_price, description, sort_order, status)
SELECT id, '成人票', COALESCE(price, 0), 
       CASE WHEN price > 0 AND price < 1000 THEN price * 1.2 ELSE NULL END,
       '景区大门票，含入园资格', 0, 'active'
FROM attractions WHERE status = 'active';
