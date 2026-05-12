-- 用户状态：封号、禁言
-- status: active-正常, banned-已封号, muted-已禁言
USE travel_website;

ALTER TABLE users ADD COLUMN status VARCHAR(20) DEFAULT 'active' COMMENT 'active-正常, banned-已封号, muted-已禁言' AFTER role;
ALTER TABLE users ADD INDEX idx_status (status);
