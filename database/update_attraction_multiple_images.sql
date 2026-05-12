-- 为景点添加多张图片（部分景点示例，可根据需要扩展）
USE travel_website;

-- 西湖 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800","https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800","https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?w=800"]' WHERE name = '西湖';

-- 故宫 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1548013146-7243f694b508?w=800","https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=800","https://images.unsplash.com/photo-1528127269322-539801943592?w=800"]' WHERE name = '故宫';

-- 长城 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=800","https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800","https://images.unsplash.com/photo-1464822759023-fed622ff2c3f?w=800"]' WHERE name = '长城';

-- 九寨沟 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800","https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=800","https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]' WHERE name = '九寨沟';

-- 黄山 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800","https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?w=800","https://images.unsplash.com/photo-1464822759023-fed622ff2c3f?w=800"]' WHERE name = '黄山';

-- 张家界 - 3张图
UPDATE attractions SET images = '["https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?w=800","https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800","https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800"]' WHERE name = '张家界';
