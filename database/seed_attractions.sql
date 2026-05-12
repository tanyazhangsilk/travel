-- 25个中国著名景点（含模拟销量，销量前5将作为首页轮播图）
-- 执行前请先运行 schema.sql。若已有景点数据，可先执行: DELETE FROM favorites; DELETE FROM comments; DELETE FROM orders; DELETE FROM attractions;

SET NAMES utf8mb4;

USE travel_website;

-- 清空现有景点（因外键约束，需先清空关联表）
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM favorites;
DELETE FROM comments;
DELETE FROM orders;
UPDATE suggestions SET attraction_id = NULL WHERE attraction_id IS NOT NULL;
DELETE FROM attractions;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入25个著名景点，sales 为模拟销量（数字越大排名越靠前，前5将作为轮播图）
INSERT INTO attractions (name, description, location, category, price, images, sales, status) VALUES
('西湖', '中国著名的风景游览胜地，世界文化遗产，西湖十景闻名天下', '浙江省杭州市', 'history', 0.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 9850, 'active'),
('故宫', '世界现存最大、最完整的木质结构古建筑群，世界文化遗产', '北京市东城区', 'history', 60.00, '["https://images.unsplash.com/photo-1548013146-7243f694b508?w=800"]', 8760, 'active'),
('长城', '世界文化遗产，中国古代的军事防御工程，中华民族的象征', '北京市延庆区', 'history', 40.00, '["https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=800"]', 7650, 'active'),
('九寨沟', '世界自然遗产，以"九寨归来不看水"而闻名', '四川省阿坝州', 'nature', 310.00, '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800"]', 6540, 'active'),
('黄山', '以奇松、怪石、云海、温泉、冬雪"五绝"著称，天下第一奇山', '安徽省黄山市', 'nature', 190.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 5430, 'active'),
('张家界', '世界自然遗产，以奇特的石英砂岩峰林地貌著称', '湖南省张家界市', 'nature', 228.00, '["https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?w=800"]', 4320, 'active'),
('丽江古城', '世界文化遗产，中国保存最完整的少数民族古城之一', '云南省丽江市', 'history', 50.00, '["https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?w=800"]', 3980, 'active'),
('桂林山水', '桂林山水甲天下，以山青、水秀、洞奇、石美而闻名', '广西桂林市', 'nature', 210.00, '["https://images.unsplash.com/photo-1552465011-b4e21bf6e79a?w=800"]', 3650, 'active'),
('泰山', '五岳之首，世界文化与自然双重遗产', '山东省泰安市', 'nature', 115.00, '["https://images.unsplash.com/photo-1548013146-7243f694b508?w=800"]', 3420, 'active'),
('鼓浪屿', '世界文化遗产，素有"海上花园"之誉', '福建省厦门市', 'beach', 100.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 3180, 'active'),
('峨眉山', '世界文化与自然双重遗产，中国四大佛教名山之一', '四川省乐山市', 'nature', 160.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 2950, 'active'),
('华山', '五岳之一，以险著称，奇险天下第一山', '陕西省渭南市', 'nature', 160.00, '["https://images.unsplash.com/photo-1464822759023-fed622ff2c3f?w=800"]', 2720, 'active'),
('敦煌莫高窟', '世界文化遗产，世界上现存规模最大、内容最丰富的佛教艺术地', '甘肃省敦煌市', 'history', 238.00, '["https://images.unsplash.com/photo-1528127269322-539801943592?w=800"]', 2490, 'active'),
('苏州园林', '世界文化遗产，中国私家园林的代表', '江苏省苏州市', 'history', 90.00, '["https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800"]', 2260, 'active'),
('武夷山', '世界文化与自然双重遗产，丹霞地貌的典型代表', '福建省南平市', 'nature', 140.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 2030, 'active'),
('乌镇', '中国最后的枕水人家，江南水乡古镇典范', '浙江省嘉兴市', 'history', 150.00, '["https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800"]', 1800, 'active'),
('黄果树瀑布', '亚洲第一大瀑布，中国最壮观的瀑布之一', '贵州省安顺市', 'nature', 180.00, '["https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=800"]', 1570, 'active'),
('布达拉宫', '世界文化遗产，西藏的象征，藏式建筑的杰出代表', '西藏拉萨市', 'history', 200.00, '["https://images.unsplash.com/photo-1548013146-7243f694b508?w=800"]', 1340, 'active'),
('长白山', '东北第一高峰，天池、瀑布、温泉、峡谷闻名', '吉林省延边州', 'nature', 125.00, '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', 1110, 'active'),
('青海湖', '中国最大的内陆咸水湖，高原明珠', '青海省海南州', 'nature', 100.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 980, 'active'),
('三亚亚龙湾', '天下第一湾，热带海滨度假胜地', '海南省三亚市', 'beach', 0.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 850, 'active'),
('承德避暑山庄', '世界文化遗产，中国四大名园之一', '河北省承德市', 'history', 130.00, '["https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800"]', 720, 'active'),
('都江堰', '世界文化遗产，中国古代水利工程的瑰宝', '四川省成都市', 'history', 80.00, '["https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=800"]', 590, 'active'),
('普陀山', '中国四大佛教名山之一，海天佛国', '浙江省舟山市', 'history', 160.00, '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', 460, 'active'),
('西双版纳', '热带雨林风光，傣族风情，动植物王国', '云南省西双版纳州', 'nature', 104.00, '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800"]', 330, 'active');

-- 更新景点坐标（用于路线规划）
UPDATE attractions SET latitude = 30.2500, longitude = 120.1386 WHERE name = '西湖';
UPDATE attractions SET latitude = 39.9163, longitude = 116.3972 WHERE name = '故宫';
UPDATE attractions SET latitude = 40.3592, longitude = 116.0202 WHERE name = '长城';
UPDATE attractions SET latitude = 33.2521, longitude = 103.9181 WHERE name = '九寨沟';
UPDATE attractions SET latitude = 30.1336, longitude = 118.3368 WHERE name = '黄山';
UPDATE attractions SET latitude = 29.1274, longitude = 110.4792 WHERE name = '张家界';
UPDATE attractions SET latitude = 26.8721, longitude = 100.2270 WHERE name = '丽江古城';
UPDATE attractions SET latitude = 25.2736, longitude = 110.2900 WHERE name = '桂林山水';
UPDATE attractions SET latitude = 36.2553, longitude = 117.1027 WHERE name = '泰山';
UPDATE attractions SET latitude = 24.4464, longitude = 118.0648 WHERE name = '鼓浪屿';
UPDATE attractions SET latitude = 29.6010, longitude = 103.4840 WHERE name = '峨眉山';
UPDATE attractions SET latitude = 34.4921, longitude = 110.0926 WHERE name = '华山';
UPDATE attractions SET latitude = 40.0316, longitude = 94.8043 WHERE name = '敦煌莫高窟';
UPDATE attractions SET latitude = 31.2989, longitude = 120.5853 WHERE name = '苏州园林';
UPDATE attractions SET latitude = 27.7566, longitude = 118.0354 WHERE name = '武夷山';
UPDATE attractions SET latitude = 30.7420, longitude = 120.4860 WHERE name = '乌镇';
UPDATE attractions SET latitude = 25.9925, longitude = 105.6667 WHERE name = '黄果树瀑布';
UPDATE attractions SET latitude = 29.6572, longitude = 91.1172 WHERE name = '布达拉宫';
UPDATE attractions SET latitude = 42.0243, longitude = 128.0573 WHERE name = '长白山';
UPDATE attractions SET latitude = 36.8932, longitude = 100.1360 WHERE name = '青海湖';
UPDATE attractions SET latitude = 18.2148, longitude = 109.6387 WHERE name = '三亚亚龙湾';
UPDATE attractions SET latitude = 41.0058, longitude = 117.9634 WHERE name = '承德避暑山庄';
UPDATE attractions SET latitude = 30.9889, longitude = 103.6181 WHERE name = '都江堰';
UPDATE attractions SET latitude = 29.9852, longitude = 122.3852 WHERE name = '普陀山';
UPDATE attractions SET latitude = 21.9402, longitude = 100.7710 WHERE name = '西双版纳';
