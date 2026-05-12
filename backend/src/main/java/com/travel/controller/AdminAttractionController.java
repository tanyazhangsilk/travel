package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.mapper.AttractionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/attractions")
@RequiredArgsConstructor
public class AdminAttractionController {

    private final AttractionMapper attractionMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 分页查询景点列表（含上下架，支持关键词、分类筛选）
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        QueryWrapper<Attraction> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("id");
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("name", keyword.trim());
        }
        if (category != null && !category.trim().isEmpty()) {
            wrapper.eq("category", category.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq("status", status.trim());
        }

        Page<Attraction> pageParam = new Page<>(page, size);
        Page<Attraction> pageResult = attractionMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    /**
     * 管理员新增景点
     */
    @PostMapping
    public Result<AttractionVO> add(@RequestBody AttractionDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            return Result.error("景点名称不能为空");
        }
        Attraction a = new Attraction();
        fillEntity(a, dto);
        a.setSales(0);
        a.setCreateTime(LocalDateTime.now());
        a.setUpdateTime(LocalDateTime.now());
        attractionMapper.insert(a);
        return Result.success("添加成功", toVO(a));
    }

    /**
     * 管理员更新景点
     */
    @PutMapping("/{id}")
    public Result<AttractionVO> update(@PathVariable Long id, @RequestBody AttractionDTO dto) {
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            return Result.error("景点不存在");
        }
        fillEntity(a, dto);
        a.setUpdateTime(LocalDateTime.now());
        attractionMapper.updateById(a);
        return Result.success("更新成功", toVO(a));
    }

    /**
     * 管理员删除景点
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            return Result.error("景点不存在");
        }
        attractionMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    /**
     * 景点图片上传（管理端）
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        String baseDir = uploadPath;
        if (!baseDir.endsWith(File.separator)) {
            baseDir = baseDir + File.separator;
        }
        String dirPath = baseDir + "attractions" + File.separator;
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(dir, newFileName);
        file.transferTo(dest);
        String url = "/uploads/attractions/" + newFileName;
        return Result.success(url);
    }

    private void fillEntity(Attraction a, AttractionDTO dto) {
        if (dto.getName() != null) a.setName(dto.getName());
        if (dto.getDescription() != null) a.setDescription(dto.getDescription());
        if (dto.getLocation() != null) a.setLocation(dto.getLocation());
        if (dto.getCategory() != null) a.setCategory(dto.getCategory());
        if (dto.getPrice() != null) a.setPrice(dto.getPrice());
        if (dto.getImages() != null) a.setImages(dto.getImages());
        if (dto.getStatus() != null) a.setStatus(dto.getStatus());
    }

    private AttractionVO toVO(Attraction a) {
        AttractionVO vo = new AttractionVO();
        vo.setId(a.getId());
        vo.setName(a.getName());
        vo.setDescription(a.getDescription());
        vo.setLocation(a.getLocation());
        vo.setCategory(a.getCategory());
        vo.setPrice(a.getPrice());
        vo.setImages(a.getImages());
        vo.setImage(extractFirstImage(a.getImages()));
        vo.setSales(a.getSales() != null ? a.getSales() : 0);
        vo.setStatus(a.getStatus());
        vo.setCreateTime(a.getCreateTime());
        vo.setUpdateTime(a.getUpdateTime());
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    @Data
    public static class AttractionDTO {
        private String name;
        private String description;
        private String location;
        private String category;
        private BigDecimal price;
        private String images; // JSON 数组字符串，如 ["url1","url2"]
        private String status; // active, inactive
    }

    @Data
    public static class AttractionVO {
        private Long id;
        private String name;
        private String description;
        private String location;
        private String category;
        private BigDecimal price;
        private String images;
        private String image; // 首图，便于列表展示
        private Integer sales;
        private String status;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
