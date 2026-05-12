package com.travel.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.entity.Attraction;
import com.travel.entity.Banner;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时，若轮播图表为空则从销量前5初始化
 */
@Component
@Order(2)
@RequiredArgsConstructor
public class BannerDataInitializer implements ApplicationRunner {

    private final BannerMapper bannerMapper;
    private final AttractionMapper attractionMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (bannerMapper.selectCount(null) > 0) {
            return;
        }
        QueryWrapper<Attraction> q = new QueryWrapper<>();
        q.eq("status", "active").orderByDesc("sales").last("LIMIT 5");
        List<Attraction> list = attractionMapper.selectList(q);
        int order = 0;
        for (Attraction a : list) {
            String img = extractFirstImage(a.getImages());
            if (img == null || img.isEmpty()) continue;
            Banner b = new Banner();
            b.setAttractionId(a.getId());
            b.setImageUrl(img);
            b.setSortOrder(order++);
            b.setStatus("active");
            bannerMapper.insert(b);
        }
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }
}
