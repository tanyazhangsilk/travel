-- 创建数据库
CREATE DATABASE IF NOT EXISTS travel_website DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE travel_website;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色：user, admin',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 景点表
CREATE TABLE IF NOT EXISTS attractions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    description TEXT COMMENT '景点描述',
    location VARCHAR(200) COMMENT '位置',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    longitude DECIMAL(10, 7) COMMENT '经度',
    category VARCHAR(50) COMMENT '分类：nature, history, theme, beach',
    price DECIMAL(10, 2) DEFAULT 0.00 COMMENT '价格',
    images TEXT COMMENT '图片URLs，JSON数组',
    sales INT DEFAULT 0 COMMENT '销量',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态：active, inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    total_price DECIMAL(10, 2) NOT NULL COMMENT '总价',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '订单状态：pending, paid, completed, cancelled',
    payment_status VARCHAR(20) DEFAULT 'unpaid' COMMENT '支付状态：unpaid, paid, refunded',
    refund_status VARCHAR(20) DEFAULT NULL COMMENT '退款状态：applying-申请中, refunded-已退款, rejected-已拒绝',
    refund_apply_time DATETIME DEFAULT NULL COMMENT '申请退款时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_refund_status (refund_status),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    content TEXT NOT NULL COMMENT '评论内容',
    images TEXT COMMENT '图片URLs，JSON数组',
    parent_id BIGINT DEFAULT NULL COMMENT '父评论ID，用于回复',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_attraction_id (attraction_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id),
    FOREIGN KEY (parent_id) REFERENCES comments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_attraction (user_id, attraction_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 论坛帖子表
CREATE TABLE IF NOT EXISTS forum_posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    images TEXT COMMENT '图片URLs，JSON数组',
    status VARCHAR(20) DEFAULT 'normal' COMMENT '状态：normal, deleted',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛帖子表';

-- 论坛回复表
CREATE TABLE IF NOT EXISTS forum_replies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content TEXT NOT NULL COMMENT '回复内容',
    images TEXT COMMENT '图片URLs，JSON数组',
    parent_id BIGINT DEFAULT NULL COMMENT '父回复ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (post_id) REFERENCES forum_posts(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parent_id) REFERENCES forum_replies(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛回复表';

-- 意见反馈表
CREATE TABLE IF NOT EXISTS suggestions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT DEFAULT NULL COMMENT '相关景点ID',
    content TEXT NOT NULL COMMENT '反馈内容',
    images TEXT COMMENT '图片URLs，JSON数组',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending, processing, completed',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意见反馈表';

-- 轮播图表
CREATE TABLE IF NOT EXISTS banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attraction_id BIGINT NOT NULL COMMENT '关联景点ID',
    image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态：active, inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_status (status),
    FOREIGN KEY (attraction_id) REFERENCES attractions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 酒店表
CREATE TABLE IF NOT EXISTS hotels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '酒店名称',
    description TEXT COMMENT '酒店描述',
    address VARCHAR(255) COMMENT '地址',
    location VARCHAR(200) COMMENT '所在城市/区域',
    images TEXT COMMENT '图片URLs，JSON数组',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态：active, inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='酒店表';

-- 房型表
CREATE TABLE IF NOT EXISTS room_types (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    hotel_id BIGINT NOT NULL COMMENT '酒店ID',
    name VARCHAR(100) NOT NULL COMMENT '房型名称',
    description TEXT COMMENT '房型描述',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '单价/晚',
    stock INT DEFAULT 10 COMMENT '可预订数量',
    images TEXT COMMENT '房型图片，JSON数组',
    status VARCHAR(20) DEFAULT 'active' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_hotel_id (hotel_id),
    FOREIGN KEY (hotel_id) REFERENCES hotels(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房型表';

-- 酒店预订订单表
CREATE TABLE IF NOT EXISTS hotel_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    hotel_id BIGINT NOT NULL COMMENT '酒店ID',
    room_type_id BIGINT NOT NULL COMMENT '房型ID',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE NOT NULL COMMENT '退房日期',
    nights INT NOT NULL DEFAULT 1 COMMENT '入住晚数',
    quantity INT DEFAULT 1 COMMENT '房间数量',
    total_price DECIMAL(10, 2) NOT NULL COMMENT '总价',
    status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending, paid, completed, cancelled',
    payment_status VARCHAR(20) DEFAULT 'unpaid' COMMENT 'unpaid, paid, refunded',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_hotel_id (hotel_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    FOREIGN KEY (room_type_id) REFERENCES room_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='酒店预订订单表';

-- 公告表
CREATE TABLE IF NOT EXISTS announcements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    status VARCHAR(20) DEFAULT 'active' COMMENT 'active, inactive',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 供应商申请表
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '申请用户ID',
    supplier_type VARCHAR(20) NOT NULL COMMENT 'hotel-酒店供应商, attraction-景区供应商',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    email VARCHAR(100) NOT NULL COMMENT '邮箱',
    work_location VARCHAR(200) NOT NULL COMMENT '工作地点',
    contact_person VARCHAR(50) NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    audit_status VARCHAR(20) DEFAULT 'pending' COMMENT '审核状态：pending, approved, rejected',
    supplier_status VARCHAR(20) DEFAULT 'inactive' COMMENT '供应商状态：inactive, active',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_audit_status (audit_status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商申请表';

-- 插入初始管理员账户（密码：admin123）
INSERT INTO users (username, password, email, role) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', 'admin@travel.com', 'admin');

-- 插入示例公告
INSERT INTO announcements (title, content, status) VALUES 
('网站服务器维护通知', '尊敬的用户：\n\n为提升服务质量，我们将于本周六凌晨2:00-6:00进行系统维护。维护期间网站可能短暂无法访问，请提前安排好您的行程。\n\n感谢您的理解与支持！', 'active'),
('春节假期营业安排', '春节假期（初一至初七）期间，客服团队将正常为您服务。祝您新春快乐，旅途愉快！', 'active');

-- 插入示例景点数据
INSERT INTO attractions (name, description, location, category, price, images, sales) VALUES
('黄山风景区', '以奇松、怪石、云海、温泉、冬雪"五绝"著称于世，拥有"天下第一奇山"之称', '安徽省黄山市', 'nature', 190.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 1234),
('九寨沟', '世界自然遗产，以"九寨归来不看水"而闻名', '四川省阿坝州', 'nature', 310.00, '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800"]', 856),
('西湖', '中国著名的风景游览胜地，世界文化遗产', '浙江省杭州市', 'history', 0.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 2345),
('张家界', '世界自然遗产，以奇特的石英砂岩峰林地貌著称', '湖南省张家界市', 'nature', 228.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 987),
('丽江古城', '世界文化遗产，中国保存最完整的少数民族古城之一', '云南省丽江市', 'history', 50.00, '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800"]', 1523),
('桂林山水', '桂林山水甲天下，以山青、水秀、洞奇、石美而闻名', '广西省桂林市', 'nature', 210.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 1120),
('泰山', '五岳之首，世界文化与自然双重遗产', '山东省泰安市', 'nature', 115.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 1890),
('鼓浪屿', '世界文化遗产，素有"海上花园"之誉', '福建省厦门市', 'beach', 100.00, '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800"]', 2100);
