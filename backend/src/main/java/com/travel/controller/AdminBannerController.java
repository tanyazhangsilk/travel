package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.Banner;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.BannerMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerMapper bannerMapper;
    private final AttractionMapper attractionMapper;

    /**
     * 轮播图列表（管理端）
     */
    @GetMapping
    public Result<List<BannerVO>> list() {
        QueryWrapper<Banner> q = new QueryWrapper<>();
        q.eq("status", "active").orderByAsc("sort_order");
        List<Banner> list = bannerMapper.selectList(q);
        List<BannerVO> voList = new ArrayList<>();
        for (Banner b : list) {
            BannerVO vo = toVO(b);
            Attraction a = attractionMapper.selectById(b.getAttractionId());
            if (a != null) {
                vo.setAttractionName(a.getName());
                vo.setAttractionLocation(a.getLocation());
                vo.setSales(a.getSales() != null ? a.getSales() : 0);
            }
            voList.add(vo);
        }
        return Result.success(voList);
    }

    /**
     * 新增轮播图
     */
    @PostMapping
    public Result<BannerVO> add(@RequestBody BannerDTO dto) {
        if (dto.getAttractionId() == null) {
            return Result.error("请选择景点");
        }
        if (dto.getImageUrl() == null || dto.getImageUrl().trim().isEmpty()) {
            return Result.error("请上传图片");
        }
        Attraction a = attractionMapper.selectById(dto.getAttractionId());
        if (a == null) {
            return Result.error("景点不存在");
        }
        List<Banner> existing = bannerMapper.selectList(new QueryWrapper<Banner>().orderByDesc("sort_order").last("LIMIT 1"));
        int maxOrder = existing.isEmpty() ? 0 : (existing.get(0).getSortOrder() != null ? existing.get(0).getSortOrder() : 0);
        Banner b = new Banner();
        b.setAttractionId(dto.getAttractionId());
        b.setImageUrl(dto.getImageUrl().trim());
        b.setSortOrder(maxOrder + 1);
        b.setStatus("active");
        bannerMapper.insert(b);
        return Result.success("添加成功", toVO(b));
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/{id}")
    public Result<BannerVO> update(@PathVariable Long id, @RequestBody BannerDTO dto) {
        Banner b = bannerMapper.selectById(id);
        if (b == null) {
            return Result.error("轮播图不存在");
        }
        if (dto.getAttractionId() != null) {
            Attraction a = attractionMapper.selectById(dto.getAttractionId());
            if (a == null) return Result.error("景点不存在");
            b.setAttractionId(dto.getAttractionId());
        }
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            b.setImageUrl(dto.getImageUrl().trim());
        }
        if (dto.getSortOrder() != null) {
            b.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            b.setStatus(dto.getStatus());
        }
        bannerMapper.updateById(b);
        return Result.success("更新成功", toVO(b));
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Banner b = bannerMapper.selectById(id);
        if (b == null) {
            return Result.error("轮播图不存在");
        }
        bannerMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    /**
     * 从销量前5初始化轮播图（清空后插入）
     */
    @PostMapping("/init-from-sales")
    public Result<?> initFromSales() {
        bannerMapper.delete(null);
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
        return Result.success("已从销量前5初始化轮播图", null);
    }

    private BannerVO toVO(Banner b) {
        BannerVO vo = new BannerVO();
        vo.setId(b.getId());
        vo.setAttractionId(b.getAttractionId());
        vo.setImageUrl(b.getImageUrl());
        vo.setImage(b.getImageUrl());
        vo.setSortOrder(b.getSortOrder() != null ? b.getSortOrder() : 0);
        vo.setStatus(b.getStatus());
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    @Data
    public static class BannerDTO {
        private Long attractionId;
        private String imageUrl;
        private Integer sortOrder;
        private String status;
    }

    @Data
    public static class BannerVO {
        private Long id;
        private Long attractionId;
        private String attractionName;
        private String attractionLocation;
        private Integer sales;
        private String imageUrl;
        private String image;
        private Integer sortOrder;
        private String status;
    }
}
