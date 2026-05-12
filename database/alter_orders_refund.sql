-- 订单表增加退款相关字段（若已按最新 schema.sql 新建库可忽略本脚本）
USE travel_website;

ALTER TABLE orders ADD COLUMN refund_status VARCHAR(20) DEFAULT NULL COMMENT '退款状态：applying-申请中, refunded-已退款, rejected-已拒绝';
ALTER TABLE orders ADD COLUMN refund_apply_time DATETIME DEFAULT NULL COMMENT '申请退款时间';
