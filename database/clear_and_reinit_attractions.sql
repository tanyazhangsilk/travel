-- 清空景点及相关数据，重启后端后由 Java 初始化器自动插入 25 个景点（确保中文正确）
-- 用于修复轮播图/景点名称显示问号乱码问题

SET NAMES utf8mb4;
USE travel_website;

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM favorites;
DELETE FROM comments;
DELETE FROM orders;
UPDATE suggestions SET attraction_id = NULL WHERE attraction_id IS NOT NULL;
DELETE FROM attractions;
SET FOREIGN_KEY_CHECKS = 1;
