package com.travel.config;

import com.travel.entity.Attraction;
import com.travel.mapper.AttractionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 应用启动时初始化25个中国著名景点（若表为空）
 * 确保中文正确存储，解决轮播图问号乱码问题
 */
@Component
@Order(1)
@RequiredArgsConstructor
public class AttractionDataInitializer implements ApplicationRunner {

    private final AttractionMapper attractionMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (attractionMapper.selectCount(null) > 0) {
            return; // 已有数据，跳过
        }
        List<Attraction> list = Arrays.asList(
            create("西湖", "中国著名的风景游览胜地，世界文化遗产，西湖十景闻名天下", "浙江省杭州市", "history", 0, "[\"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800\"]", 9850),
            create("故宫", "世界现存最大、最完整的木质结构古建筑群，世界文化遗产", "北京市东城区", "history", 60, "[\"https://images.unsplash.com/photo-1548013146-7243f694b508?w=800\"]", 8760),
            create("长城", "世界文化遗产，中国古代的军事防御工程，中华民族的象征", "北京市延庆区", "history", 40, "[\"https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=800\"]", 7650),
            create("九寨沟", "世界自然遗产，以\"九寨归来不看水\"而闻名", "四川省阿坝州", "nature", 310, "[\"https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800\"]", 6540),
            create("黄山", "以奇松、怪石、云海、温泉、冬雪\"五绝\"著称，天下第一奇山", "安徽省黄山市", "nature", 190, "[\"https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800\"]", 5430),
            create("张家界", "世界自然遗产，以奇特的石英砂岩峰林地貌著称", "湖南省张家界市", "nature", 228, "[\"https://images.unsplash.com/photo-1513836279014-a89f7a76ae86?w=800\"]", 4320),
            create("丽江古城", "世界文化遗产，中国保存最完整的少数民族古城之一", "云南省丽江市", "history", 50, "[\"https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?w=800\"]", 3980),
            create("桂林山水", "桂林山水甲天下，以山青、水秀、洞奇、石美而闻名", "广西桂林市", "nature", 210, "[\"https://images.unsplash.com/photo-1552465011-b4e21bf6e79a?w=800\"]", 3650),
            create("泰山", "五岳之首，世界文化与自然双重遗产", "山东省泰安市", "nature", 115, "[\"https://images.unsplash.com/photo-1548013146-7243f694b508?w=800\"]", 3420),
            create("鼓浪屿", "世界文化遗产，素有\"海上花园\"之誉", "福建省厦门市", "beach", 100, "[\"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800\"]", 3180),
            create("峨眉山", "世界文化与自然双重遗产，中国四大佛教名山之一", "四川省乐山市", "nature", 160, "[\"https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800\"]", 2950),
            create("华山", "五岳之一，以险著称，奇险天下第一山", "陕西省渭南市", "nature", 160, "[\"https://images.unsplash.com/photo-1464822759023-fed622ff2c3f?w=800\"]", 2720),
            create("敦煌莫高窟", "世界文化遗产，世界上现存规模最大、内容最丰富的佛教艺术地", "甘肃省敦煌市", "history", 238, "[\"https://images.unsplash.com/photo-1528127269322-539801943592?w=800\"]", 2490),
            create("苏州园林", "世界文化遗产，中国私家园林的代表", "江苏省苏州市", "history", 90, "[\"https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800\"]", 2260),
            create("武夷山", "世界文化与自然双重遗产，丹霞地貌的典型代表", "福建省南平市", "nature", 140, "[\"https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800\"]", 2030),
            create("乌镇", "中国最后的枕水人家，江南水乡古镇典范", "浙江省嘉兴市", "history", 150, "[\"https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800\"]", 1800),
            create("黄果树瀑布", "亚洲第一大瀑布，中国最壮观的瀑布之一", "贵州省安顺市", "nature", 180, "[\"https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=800\"]", 1570),
            create("布达拉宫", "世界文化遗产，西藏的象征，藏式建筑的杰出代表", "西藏拉萨市", "history", 200, "[\"https://images.unsplash.com/photo-1548013146-7243f694b508?w=800\"]", 1340),
            create("长白山", "东北第一高峰，天池、瀑布、温泉、峡谷闻名", "吉林省延边州", "nature", 125, "[\"https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800\"]", 1110),
            create("青海湖", "中国最大的内陆咸水湖，高原明珠", "青海省海南州", "nature", 100, "[\"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800\"]", 980),
            create("三亚亚龙湾", "天下第一湾，热带海滨度假胜地", "海南省三亚市", "beach", 0, "[\"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800\"]", 850),
            create("承德避暑山庄", "世界文化遗产，中国四大名园之一", "河北省承德市", "history", 130, "[\"https://images.unsplash.com/photo-1545569341-9eb8b30979d9?w=800\"]", 720),
            create("都江堰", "世界文化遗产，中国古代水利工程的瑰宝", "四川省成都市", "history", 80, "[\"https://images.unsplash.com/photo-1433086966358-54859d0ed716?w=800\"]", 590),
            create("普陀山", "中国四大佛教名山之一，海天佛国", "浙江省舟山市", "history", 160, "[\"https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800\"]", 460),
            create("西双版纳", "热带雨林风光，傣族风情，动植物王国", "云南省西双版纳州", "nature", 104, "[\"https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800\"]", 330)
        );
        for (Attraction a : list) {
            attractionMapper.insert(a);
        }
    }

    private Attraction create(String name, String desc, String location, String category, int price, String images, int sales) {
        Attraction a = new Attraction();
        a.setName(name);
        a.setDescription(desc);
        a.setLocation(location);
        a.setCategory(category);
        a.setPrice(BigDecimal.valueOf(price));
        a.setImages(images);
        a.setSales(sales);
        a.setStatus("active");
        return a;
    }
}
