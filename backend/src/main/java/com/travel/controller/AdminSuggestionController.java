package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.Suggestion;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.SuggestionMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/admin/suggestions")
@RequiredArgsConstructor
public class AdminSuggestionController {

    private final SuggestionMapper suggestionMapper;
    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;

    /**
     * 管理端意见列表
     */
    @GetMapping
    public Result<List<SuggestionVO>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long attractionId,
            @RequestParam(required = false) String keyword) {

        QueryWrapper<Suggestion> wrapper = new QueryWrapper<>();
        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status.trim())) {
            wrapper.eq("status", status.trim());
        }
        if (attractionId != null) {
            wrapper.eq("attraction_id", attractionId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("content", keyword.trim());
        }
        wrapper.orderByDesc("create_time");

        List<Suggestion> list = suggestionMapper.selectList(wrapper);
        List<SuggestionVO> voList = new ArrayList<>();
        for (Suggestion s : list) {
            User user = userMapper.selectById(s.getUserId());
            Attraction a = s.getAttractionId() != null ? attractionMapper.selectById(s.getAttractionId()) : null;
            SuggestionVO vo = new SuggestionVO();
            vo.setId(s.getId());
            vo.setUserId(s.getUserId());
            vo.setUsername(user != null ? user.getUsername() : null);
            vo.setAttractionId(s.getAttractionId());
            vo.setAttractionName(a != null ? a.getName() : null);
            vo.setContent(s.getContent());
            vo.setImages(s.getImages());
            vo.setStatus(s.getStatus());
            vo.setCreateTime(s.getCreateTime());
            returnListAdd(voList, vo);
        }
        return Result.success(voList);
    }

    private void returnListAdd(List<SuggestionVO> voList, SuggestionVO vo) {
        voList.add(vo);
    }

    /**
     * 更新意见状态
     */
    @PutMapping("/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusDTO dto) {
        Suggestion s = suggestionMapper.selectById(id);
        if (s == null) {
            return Result.error("意见不存在");
        }
        if (dto.getStatus() != null && !dto.getStatus().trim().isEmpty()) {
            s.setStatus(dto.getStatus().trim());
            s.setUpdateTime(LocalDateTime.now());
            suggestionMapper.updateById(s);
        }
        return Result.success("更新成功", null);
    }

    @Data
    public static class UpdateStatusDTO {
        private String status;
    }

    @Data
    public static class SuggestionVO {
        private Long id;
        private Long userId;
        private String username;
        private Long attractionId;
        private String attractionName;
        private String content;
        private String images;
        private String status;
        private LocalDateTime createTime;
    }
}

