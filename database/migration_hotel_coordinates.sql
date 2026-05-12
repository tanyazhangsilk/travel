-- 为酒店表添加经纬度字段，用于距离排序
ALTER TABLE hotels ADD COLUMN latitude DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度' AFTER location;
ALTER TABLE hotels ADD COLUMN longitude DECIMAL(10, 7) DEFAULT NULL COMMENT '经度' AFTER latitude;

-- 为已有酒店填入近似坐标
UPDATE hotels SET latitude = 30.2500, longitude = 120.1386 WHERE name = '西湖国宾馆';
UPDATE hotels SET latitude = 39.9163, longitude = 116.3972 WHERE name = '故宫景山酒店';
UPDATE hotels SET latitude = 33.2521, longitude = 103.9181 WHERE name = '九寨沟喜来登';
UPDATE hotels SET latitude = 30.1336, longitude = 118.3368 WHERE name = '黄山雲亼山宿';
UPDATE hotels SET latitude = 29.1274, longitude = 110.4792 WHERE name = '张家界京武铂尔曼';
