package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.AttractionTicket;
import com.travel.entity.Banner;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.AttractionTicketMapper;
import com.travel.mapper.BannerMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/attractions")
@RequiredArgsConstructor
public class AttractionController {

    private final AttractionMapper attractionMapper;
    private final BannerMapper bannerMapper;
    private final AttractionTicketMapper ticketMapper;

    /**
     * 景点列表
     */
    @GetMapping("/list")
    public Result<List<AttractionVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        QueryWrapper<Attraction> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "active")
               .orderByDesc("sales");

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("name", keyword.trim());
        }
        if (category != null && !category.trim().isEmpty()) {
            wrapper.eq("category", category.trim());
        }

        List<Attraction> list = attractionMapper.selectList(wrapper);
        List<AttractionVO> voList = list.stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return Result.success(voList);
    }

    /**
     * 首页轮播图：优先使用管理端配置的轮播图，无数据时按销量前5
     */
    @GetMapping("/banners")
    public Result<List<BannerVO>> banners() {
        QueryWrapper<Banner> bw = new QueryWrapper<>();
        bw.eq("status", "active").orderByAsc("sort_order");
        List<Banner> bannerList = bannerMapper.selectList(bw);
        List<BannerVO> banners = new ArrayList<>();
        for (Banner b : bannerList) {
            Attraction a = attractionMapper.selectById(b.getAttractionId());
            if (a == null) continue;
            String img = b.getImageUrl() != null ? b.getImageUrl() : extractFirstImage(a.getImages());
            if (img == null || img.isEmpty()) continue;
            banners.add(toBannerVO(a, img));
        }
        if (banners.isEmpty()) {
            QueryWrapper<Attraction> q = new QueryWrapper<>();
            q.eq("status", "active").orderByDesc("sales").last("LIMIT 5");
            for (Attraction a : attractionMapper.selectList(q)) {
                String img = extractFirstImage(a.getImages());
                if (img == null || img.isEmpty()) continue;
                banners.add(toBannerVO(a, img));
            }
        }
        return Result.success(banners);
    }

    private BannerVO toBannerVO(Attraction a, String img) {
        BannerVO vo = new BannerVO();
        vo.setImage(img);
        vo.setTitle(a.getName());
        vo.setDescription(a.getLocation() != null ? "位于 " + a.getLocation() : "");
        vo.setAttractionId(a.getId());
        return vo;
    }

    /**
     * 某景点的门票列表
     */
    @GetMapping("/detail/{id}/tickets")
    public Result<List<TicketVO>> tickets(@PathVariable Long id) {
        QueryWrapper<AttractionTicket> q = new QueryWrapper<>();
        q.eq("attraction_id", id).eq("status", "active").orderByAsc("sort_order").orderByAsc("price");
        List<AttractionTicket> list = ticketMapper.selectList(q);
        List<TicketVO> voList = list.stream().map(t -> {
            TicketVO v = new TicketVO();
            v.setId(t.getId());
            v.setAttractionId(t.getAttractionId());
            v.setName(t.getName());
            v.setPrice(t.getPrice());
            v.setOriginalPrice(t.getOriginalPrice());
            v.setDescription(t.getDescription());
            return v;
        }).collect(Collectors.toList());
        return Result.success(voList);
    }

    /**
     * 景点详情
     */
    @GetMapping("/detail/{id}")
    public Result<AttractionVO> detail(@PathVariable Long id) {
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            return Result.error(404, "景点不存在");
        }
        return Result.success(toVO(a));
    }

    private AttractionVO toVO(Attraction a) {
        AttractionVO vo = new AttractionVO();
        vo.setId(a.getId());
        vo.setName(a.getName());
        vo.setDescription(a.getDescription());
        vo.setLocation(a.getLocation());
        vo.setLatitude(a.getLatitude());
        vo.setLongitude(a.getLongitude());
        vo.setCategory(a.getCategory());
        vo.setPrice(a.getPrice());
        vo.setImage(extractFirstImage(a.getImages()));
        vo.setImages(a.getImages());
        vo.setSales(a.getSales() != null ? a.getSales() : 0);
        vo.setRating(4.5); // 可后续从数据库或评分表计算
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    @Data
    public static class BannerVO {
        private String image;
        private String title;
        private String description;
        private Long attractionId;
    }

    @Data
    public static class TicketVO {
        private Long id;
        private Long attractionId;
        private String name;
        private java.math.BigDecimal price;
        private java.math.BigDecimal originalPrice;
        private String description;
    }

    @Data
    public static class AttractionVO {
        private Long id;
        private String name;
        private String description;
        private String location;
        private Double latitude;
        private Double longitude;
        private String category;
        private java.math.BigDecimal price;
        private String image;
        private String images;
        private Integer sales;
        private Double rating;
    }
}
