-- 迁移脚本：为已有数据库添加酒店、公告、供应商等新表
-- 请在 travel_website 数据库中执行本脚本

USE travel_website;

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
