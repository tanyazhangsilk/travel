-- 为景点表添加经纬度字段，用于路线规划
-- 若列已存在（如新 schema 或重复执行），可注释掉前两行，只保留 UPDATE
ALTER TABLE attractions ADD COLUMN latitude DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度' AFTER location;
ALTER TABLE attractions ADD COLUMN longitude DECIMAL(10, 7) DEFAULT NULL COMMENT '经度' AFTER latitude;

-- 为已有景点填入近似坐标（按插入顺序，与 seed_attractions 一致）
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
