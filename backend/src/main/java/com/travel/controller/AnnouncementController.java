package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Announcement;
import com.travel.mapper.AnnouncementMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementMapper announcementMapper;

    /**
     * 公告列表（用户端，仅展示已发布）
     */
    @GetMapping("/list")
    public Result<List<AnnouncementVO>> list() {
        QueryWrapper<Announcement> q = new QueryWrapper<>();
        q.eq("status", "active").orderByDesc("create_time");
        List<Announcement> list = announcementMapper.selectList(q);
        return Result.success(list.stream().map(this::toVO).collect(Collectors.toList()));
    }

    @GetMapping("/detail/{id}")
    public Result<AnnouncementVO> detail(@PathVariable Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) return Result.error("公告不存在");
        return Result.success(toVO(a));
    }

    private AnnouncementVO toVO(Announcement a) {
        AnnouncementVO vo = new AnnouncementVO();
        vo.setId(a.getId());
        vo.setTitle(a.getTitle());
        vo.setContent(a.getContent());
        vo.setCreateTime(a.getCreateTime());
        return vo;
    }

    @Data
    public static class AnnouncementVO {
        private Long id;
        private String title;
        private String content;
        private java.time.LocalDateTime createTime;
    }
}
