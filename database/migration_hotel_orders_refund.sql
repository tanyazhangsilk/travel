-- 酒店订单增加退款申请字段（与景区门票一致）
USE travel_website;

ALTER TABLE hotel_orders ADD COLUMN refund_status VARCHAR(20) DEFAULT NULL COMMENT 'applying-申请中, refunded-已退款, rejected-已拒绝' AFTER payment_status;
ALTER TABLE hotel_orders ADD COLUMN refund_apply_time DATETIME DEFAULT NULL COMMENT '申请退款时间' AFTER refund_status;
ALTER TABLE hotel_orders ADD INDEX idx_refund_status (refund_status);
