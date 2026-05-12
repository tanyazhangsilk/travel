-- 论坛回复表增加图片字段
USE travel_website;
ALTER TABLE forum_replies ADD COLUMN images TEXT COMMENT '图片URLs，JSON数组';
