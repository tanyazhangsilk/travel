package com.travel.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.entity.Attraction;
import com.travel.mapper.AttractionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时为销量为0的景点填充模拟销量，便于轮播图按销量排名展示
 */
@Component
@Order(3)
@RequiredArgsConstructor
public class AttractionSalesInitializer implements ApplicationRunner {

    private final AttractionMapper attractionMapper;

    private static final int[] SIMULATED_SALES = {
        9850, 8760, 7650, 6540, 5430, 4320, 3980, 3650, 3420, 3180,
        2950, 2720, 2490, 2260, 2030, 1800, 1570, 1340, 1110, 980,
        850, 720, 590, 460, 330
    };

    @Override
    public void run(ApplicationArguments args) {
        QueryWrapper<Attraction> q = new QueryWrapper<>();
        q.orderByAsc("id");
        List<Attraction> list = attractionMapper.selectList(q);
        for (int i = 0; i < list.size(); i++) {
            Attraction a = list.get(i);
            if (a.getSales() != null && a.getSales() > 0) continue;
            int sales = SIMULATED_SALES[i % SIMULATED_SALES.length];
            a.setSales(sales);
            attractionMapper.updateById(a);
        }
    }
}
