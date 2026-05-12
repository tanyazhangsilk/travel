package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.Announcement;
import com.travel.mapper.AnnouncementMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/announcements")
@RequiredArgsConstructor
public class AdminAnnouncementController {

    private final AnnouncementMapper announcementMapper;

    @GetMapping
    public Result<Map<String, Object>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) String keyword) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Announcement> q = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            q.like("title", keyword);
        }
        q.orderByDesc("create_time");
        Page<Announcement> result = announcementMapper.selectPage(page, q);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @PostMapping
    public Result<?> create(@RequestBody AnnouncementDTO dto) {
        Announcement a = new Announcement();
        a.setTitle(dto.getTitle());
        a.setContent(dto.getContent());
        a.setStatus(dto.getStatus() != null ? dto.getStatus() : "active");
        a.setCreateTime(LocalDateTime.now());
        a.setUpdateTime(LocalDateTime.now());
        announcementMapper.insert(a);
        return Result.success("发布成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody AnnouncementDTO dto) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) return Result.error("公告不存在");
        a.setTitle(dto.getTitle());
        a.setContent(dto.getContent());
        if (dto.getStatus() != null) a.setStatus(dto.getStatus());
        a.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(a);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Data
    public static class AnnouncementDTO {
        private String title;
        private String content;
        private String status;
    }
}
