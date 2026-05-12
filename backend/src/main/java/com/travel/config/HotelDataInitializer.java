package com.travel.config;

import com.travel.entity.Hotel;
import com.travel.entity.RoomType;
import com.travel.mapper.HotelMapper;
import com.travel.mapper.RoomTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class HotelDataInitializer implements ApplicationRunner {

    private final HotelMapper hotelMapper;
    private final RoomTypeMapper roomTypeMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (hotelMapper.selectCount(null) > 0) return;

        List<Object[]> hotels = Arrays.asList(
            new Object[]{"西湖国宾馆", "毗邻西湖，环境优雅，服务一流", "浙江省杭州市杨公堤18号", "杭州市",
                "[\"https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800\"]", 30.2500, 120.1386},
            new Object[]{"故宫景山酒店", "位于景山公园旁，可眺望故宫", "北京市西城区景山前街1号", "北京市",
                "[\"https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?w=800\"]", 39.9163, 116.3972},
            new Object[]{"九寨沟喜来登", "九寨沟景区门口，出行便利", "四川省阿坝州九寨沟县漳扎镇", "九寨沟",
                "[\"https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800\"]", 33.2521, 103.9181},
            new Object[]{"黄山雲亼山宿", "黄山脚下，观云海日出", "安徽省黄山市汤口镇", "黄山市",
                "[\"https://images.unsplash.com/photo-1578681994506-b8f463449011?w=800\"]", 30.1336, 118.3368},
            new Object[]{"张家界京武铂尔曼", "张家界武陵源景区附近", "湖南省张家界市武陵源区", "张家界市",
                "[\"https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800\"]", 29.1274, 110.4792}
        );

        for (Object[] row : hotels) {
            Hotel h = new Hotel();
            h.setName((String) row[0]);
            h.setDescription((String) row[1]);
            h.setAddress((String) row[2]);
            h.setLocation((String) row[3]);
            h.setImages((String) row[4]);
            h.setLatitude(row.length > 6 ? (Double) row[5] : null);
            h.setLongitude(row.length > 6 ? (Double) row[6] : null);
            h.setStatus("active");
            hotelMapper.insert(h);

            Long hotelId = h.getId();
            addRoom(hotelId, "标准间", "含双早", new BigDecimal("388"));
            addRoom(hotelId, "豪华大床房", "含双早，观景阳台", new BigDecimal("588"));
            addRoom(hotelId, "套房", "含双早，行政酒廊", new BigDecimal("1288"));
        }
    }

    private void addRoom(Long hotelId, String name, String desc, BigDecimal price) {
        RoomType rt = new RoomType();
        rt.setHotelId(hotelId);
        rt.setName(name);
        rt.setDescription(desc);
        rt.setPrice(price);
        rt.setStock(10);
        rt.setStatus("active");
        roomTypeMapper.insert(rt);
    }
}
