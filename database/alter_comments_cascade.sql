-- 为 comments 表的 parent_id 外键添加 ON DELETE CASCADE
-- 删除父评论时，数据库会自动级联删除所有子评论，解决外键约束错误
-- 若约束名不是 comments_ibfk_3，请先执行下方查询获取实际名称后替换

-- 查询约束名（可选）: SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE 
--   WHERE TABLE_SCHEMA='travel_website' AND TABLE_NAME='comments' AND COLUMN_NAME='parent_id';

ALTER TABLE comments DROP FOREIGN KEY comments_ibfk_3;
ALTER TABLE comments ADD CONSTRAINT comments_parent_fk 
  FOREIGN KEY (parent_id) REFERENCES comments(id) ON DELETE CASCADE;
