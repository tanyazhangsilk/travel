package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Comment;
import com.travel.entity.User;
import com.travel.mapper.CommentMapper;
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
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 获取某个景点的评论列表
     */
    @GetMapping("/attraction/{attractionId}")
    public Result<List<CommentVO>> listByAttraction(@PathVariable Long attractionId) {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("attraction_id", attractionId)
               .orderByDesc("create_time");

        List<Comment> list = commentMapper.selectList(wrapper);
        List<CommentVO> voList = list.stream().map(c -> {
            User user = userMapper.selectById(c.getUserId());
            CommentVO vo = new CommentVO();
            vo.setId(c.getId());
            vo.setUserId(c.getUserId());
            vo.setAttractionId(c.getAttractionId());
            vo.setContent(c.getContent());
            vo.setImages(c.getImages());
            vo.setParentId(c.getParentId());
            vo.setCreateTime(c.getCreateTime());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setUserAvatar(user.getAvatar());
            }
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    /**
     * 发表对景点的评论
     */
    @PostMapping("/attraction/{attractionId}")
    public Result<CommentVO> addComment(@PathVariable Long attractionId,
                                        @Valid @RequestBody AddCommentDTO dto) {
        User current = getCurrentUser();
        if ("muted".equalsIgnoreCase(current.getStatus())) {
            return Result.error("您已被禁言，无法发表评论");
        }
        if ("banned".equalsIgnoreCase(current.getStatus())) {
            return Result.error("账号已被封禁");
        }

        Comment comment = new Comment();
        comment.setUserId(current.getId());
        comment.setAttractionId(attractionId);
        comment.setContent(dto.getContent());
        comment.setImages(dto.getImages());
        comment.setParentId(dto.getParentId());
        comment.setCreateTime(LocalDateTime.now());

        commentMapper.insert(comment);

        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setUserId(comment.getUserId());
        vo.setAttractionId(comment.getAttractionId());
        vo.setContent(comment.getContent());
        vo.setImages(comment.getImages());
        vo.setParentId(comment.getParentId());
        vo.setCreateTime(comment.getCreateTime());
        vo.setUsername(current.getUsername());
        vo.setUserAvatar(current.getAvatar());

        return Result.success("评论成功", vo);
    }

    /**
     * 删除评论（本人或管理员）
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteComment(@PathVariable Long id) {
        User current = getCurrentUser();
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        // 仅允许评论作者或管理员删除
        boolean isOwner = comment.getUserId().equals(current.getId());
        boolean isAdmin = "admin".equalsIgnoreCase(current.getRole());
        if (!isOwner && !isAdmin) {
            return Result.error("无权删除该评论");
        }
        deleteCommentWithReplies(id);
        return Result.success("删除成功", null);
    }

    /**
     * 上传评论图片
     */
    @PostMapping("/upload")
    public Result<String> uploadCommentImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        String baseDir = uploadPath;
        if (!baseDir.endsWith(File.separator)) {
            baseDir = baseDir + File.separator;
        }
        String commentDirPath = baseDir + "comments" + File.separator;
        File commentDir = new File(commentDirPath);
        if (!commentDir.exists()) {
            commentDir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(commentDir, newFileName);

        file.transferTo(dest);

        String url = "/uploads/comments/" + newFileName;
        return Result.success(url);
    }

    private void deleteCommentWithReplies(Long commentId) {
        List<Comment> children = commentMapper.selectList(new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, commentId));
        for (Comment child : children) {
            deleteCommentWithReplies(child.getId());
        }
        commentMapper.deleteById(commentId);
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
    public static class AddCommentDTO {
        /**
         * 评论文本内容（可为空，当仅有图片时）
         */
        private String content;

        private Long parentId;

        /**
         * 图片 URLs，JSON 数组字符串
         */
        private String images;
    }

    @Data
    public static class CommentVO {
        private Long id;
        private Long userId;
        private Long attractionId;
        private String content;
        private String images;
        private Long parentId;
        private LocalDateTime createTime;

        private String username;
        private String userAvatar;
    }
}
