-- 评论与论坛回复示例数据（执行前需已运行 schema.sql）
-- 用户 id=1 为管理员；attractions 表需有数据（schema 已插入 id 1-8）

-- 景点评论
INSERT IGNORE INTO comments (user_id, attraction_id, content, create_time) VALUES
(1, 1, '黄山真是太美了，云海日出让人难忘！', NOW() - INTERVAL 5 DAY),
(1, 2, '九寨沟的水清澈见底，强烈推荐！', NOW() - INTERVAL 4 DAY),
(1, 3, '西湖免费开放，适合周末休闲漫步。', NOW() - INTERVAL 3 DAY),
(1, 1, '第二次来黄山，依然震撼。', NOW() - INTERVAL 2 DAY),
(1, 4, '张家界的玻璃栈道很刺激！', NOW() - INTERVAL 1 DAY);

-- 论坛帖子
INSERT INTO forum_posts (user_id, title, content, status, create_time) VALUES
(1, '五一去哪玩比较好？', '大家有推荐的目的地吗？', 'normal', NOW() - INTERVAL 3 DAY);

-- 论坛回复（post_id=1，若 forum_posts 自增从 1 开始则正确）
INSERT INTO forum_replies (post_id, user_id, content, create_time)
SELECT id, 1, '可以考虑去丽江或桂林，人相对少一些。', NOW() - INTERVAL 2 DAY FROM forum_posts WHERE status='normal' ORDER BY id LIMIT 1;
INSERT INTO forum_replies (post_id, user_id, content, create_time)
SELECT id, 1, '黄山和张家界也不错，风景绝佳。', NOW() - INTERVAL 1 DAY FROM forum_posts WHERE status='normal' ORDER BY id LIMIT 1;
