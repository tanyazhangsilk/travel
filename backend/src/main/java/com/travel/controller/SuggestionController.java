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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionMapper suggestionMapper;
    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 用户提交意见
     */
    @PostMapping
    public Result<SuggestionVO> addSuggestion(@Valid @RequestBody AddSuggestionDTO dto) {
        User current = getCurrentUser();

        Suggestion suggestion = new Suggestion();
        suggestion.setUserId(current.getId());
        suggestion.setAttractionId(dto.getAttractionId());
        suggestion.setContent(dto.getContent());
        suggestion.setImages(dto.getImages());
        suggestion.setStatus("pending");
        suggestion.setCreateTime(LocalDateTime.now());
        suggestion.setUpdateTime(LocalDateTime.now());

        suggestionMapper.insert(suggestion);

        Attraction attraction = suggestion.getAttractionId() != null
                ? attractionMapper.selectById(suggestion.getAttractionId())
                : null;
        SuggestionVO vo = toVO(suggestion, current, attraction);
        return Result.success("提交成功", vo);
    }

    /**
     * 当前用户的意见列表
     */
    @GetMapping("/my")
    public Result<List<SuggestionVO>> listMySuggestions() {
        User current = getCurrentUser();

        QueryWrapper<Suggestion> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", current.getId())
               .orderByDesc("create_time");

        List<Suggestion> list = suggestionMapper.selectList(wrapper);
        List<SuggestionVO> voList = new ArrayList<>();
        for (Suggestion s : list) {
            Attraction a = s.getAttractionId() != null ? attractionMapper.selectById(s.getAttractionId()) : null;
            voList.add(toVO(s, current, a));
        }
        return Result.success(voList);
    }

    /**
     * 用户删除自己的意见
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteMySuggestion(@PathVariable Long id) {
        User current = getCurrentUser();
        Suggestion s = suggestionMapper.selectById(id);
        if (s == null) {
            return Result.error("意见不存在");
        }
        if (!s.getUserId().equals(current.getId())) {
            return Result.error("无权删除该意见");
        }
        suggestionMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    private SuggestionVO toVO(Suggestion s, User user, Attraction a) {
        SuggestionVO vo = new SuggestionVO();
        vo.setId(s.getId());
        vo.setUserId(s.getUserId());
        vo.setUsername(user != null ? user.getUsername() : null);
        vo.setAttractionId(s.getAttractionId());
        if (a != null) {
            vo.setAttractionName(a.getName());
        }
        vo.setContent(s.getContent());
        vo.setImages(s.getImages());
        vo.setStatus(s.getStatus());
        vo.setCreateTime(s.getCreateTime());
        return vo;
    }

    /**
     * 上传意见图片
     */
    @PostMapping("/upload")
    public Result<String> uploadSuggestionImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        String baseDir = uploadPath;
        if (!baseDir.endsWith(File.separator)) {
            baseDir = baseDir + File.separator;
        }
        String dirPath = baseDir + "suggestions" + File.separator;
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

        String url = "/uploads/suggestions/" + newFileName;
        return Result.success(url);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("未登录或登录已过期");
        }
        String username = authentication.getName();
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }

    @Data
    public static class AddSuggestionDTO {
        private Long attractionId;

        private String content;

        /**
         * 图片 URLs，JSON 数组字符串
         */
        private String images;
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

