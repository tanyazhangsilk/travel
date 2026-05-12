package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.ForumPost;
import com.travel.entity.ForumReply;
import com.travel.entity.User;
import com.travel.mapper.ForumPostMapper;
import com.travel.mapper.ForumReplyMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/forum")
@RequiredArgsConstructor
public class ForumController {

    private final ForumPostMapper forumPostMapper;
    private final ForumReplyMapper forumReplyMapper;
    private final UserMapper userMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 分页获取帖子列表（仅 normal 状态）
     */
    @GetMapping("/posts")
    public Result<Map<String, Object>> listPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        LambdaQueryWrapper<ForumPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ForumPost::getStatus, "normal").orderByDesc(ForumPost::getCreateTime);

        Page<ForumPost> pageParam = new Page<>(page, size);
        Page<ForumPost> pageResult = forumPostMapper.selectPage(pageParam, wrapper);

        List<PostVO> voList = pageResult.getRecords().stream().map(this::toPostVO).collect(Collectors.toList());
        // 填充回复数
        for (PostVO vo : voList) {
            long count = forumReplyMapper.selectCount(
                    new LambdaQueryWrapper<ForumReply>().eq(ForumReply::getPostId, vo.getId()));
            vo.setReplyCount((int) count);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", voList);
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/posts/{id}")
    public Result<PostVO> getPost(@PathVariable Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post == null || !"normal".equals(post.getStatus())) {
            return Result.error(404, "帖子不存在");
        }
        PostVO vo = toPostVO(post);
        long count = forumReplyMapper.selectCount(
                new LambdaQueryWrapper<ForumReply>().eq(ForumReply::getPostId, id));
        vo.setReplyCount((int) count);
        return Result.success(vo);
    }

    /**
     * 发表帖子（需登录）
     */
    @PostMapping("/posts")
    public Result<PostVO> createPost(@RequestBody CreatePostDTO dto) {
        User current = getCurrentUser();
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        ForumPost post = new ForumPost();
        post.setUserId(current.getId());
        post.setTitle(dto.getTitle().trim());
        post.setContent(dto.getContent() != null ? dto.getContent().trim() : "");
        post.setImages(dto.getImages());
        post.setStatus("normal");
        post.setCreateTime(LocalDateTime.now());
        forumPostMapper.insert(post);
        PostVO vo = toPostVO(post);
        vo.setReplyCount(0);
        return Result.success("发布成功", vo);
    }

    /**
     * 论坛图片上传（帖子/回复通用）
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        User current = getCurrentUser();
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        String baseDir = uploadPath;
        if (!baseDir.endsWith(File.separator)) {
            baseDir = baseDir + File.separator;
        }
        File dir = new File(baseDir + "forum");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File dest = new File(dir, newFileName);
        file.transferTo(dest);
        return Result.success("/uploads/forum/" + newFileName);
    }

    /**
     * 获取帖子下的回复列表（扁平，含 parentId）
     */
    @GetMapping("/posts/{postId}/replies")
    public Result<List<ReplyVO>> listReplies(@PathVariable Long postId) {
        LambdaQueryWrapper<ForumReply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ForumReply::getPostId, postId).orderByAsc(ForumReply::getCreateTime);
        List<ForumReply> list = forumReplyMapper.selectList(wrapper);
        List<ReplyVO> voList = list.stream().map(this::toReplyVO).collect(Collectors.toList());
        return Result.success(voList);
    }

    /**
     * 发表回复（需登录）
     */
    @PostMapping("/posts/{postId}/replies")
    public Result<ReplyVO> addReply(@PathVariable Long postId, @RequestBody AddReplyDTO dto) {
        User current = getCurrentUser();
        ForumPost post = forumPostMapper.selectById(postId);
        if (post == null || !"normal".equals(post.getStatus())) {
            return Result.error("帖子不存在");
        }
        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }
        ForumReply reply = new ForumReply();
        reply.setPostId(postId);
        reply.setUserId(current.getId());
        reply.setContent(dto.getContent().trim());
        reply.setImages(dto.getImages());
        reply.setParentId(dto.getParentId());
        reply.setCreateTime(LocalDateTime.now());
        forumReplyMapper.insert(reply);
        ReplyVO vo = toReplyVO(reply);
        return Result.success("回复成功", vo);
    }

    /**
     * 删除自己的回复
     */
    @DeleteMapping("/replies/{id}")
    public Result<?> deleteReply(@PathVariable Long id) {
        User current = getCurrentUser();
        ForumReply reply = forumReplyMapper.selectById(id);
        if (reply == null) {
            return Result.error("回复不存在");
        }
        if (!reply.getUserId().equals(current.getId())) {
            return Result.error("无权删除");
        }
        deleteForumReplyWithChildren(id);
        return Result.success("已删除", null);
    }

    private void deleteForumReplyWithChildren(Long replyId) {
        List<ForumReply> children = forumReplyMapper.selectList(new LambdaQueryWrapper<ForumReply>().eq(ForumReply::getParentId, replyId));
        for (ForumReply child : children) {
            deleteForumReplyWithChildren(child.getId());
        }
        forumReplyMapper.deleteById(replyId);
    }

    private PostVO toPostVO(ForumPost p) {
        PostVO vo = new PostVO();
        vo.setId(p.getId());
        vo.setUserId(p.getUserId());
        vo.setTitle(p.getTitle());
        vo.setContent(p.getContent());
        vo.setImages(p.getImages());
        vo.setStatus(p.getStatus());
        vo.setCreateTime(p.getCreateTime());
        User user = p.getUserId() != null ? userMapper.selectById(p.getUserId()) : null;
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setUserAvatar(user.getAvatar());
        }
        return vo;
    }

    private ReplyVO toReplyVO(ForumReply r) {
        ReplyVO vo = new ReplyVO();
        vo.setId(r.getId());
        vo.setPostId(r.getPostId());
        vo.setUserId(r.getUserId());
        vo.setContent(r.getContent());
        vo.setImages(r.getImages());
        vo.setParentId(r.getParentId());
        vo.setCreateTime(r.getCreateTime());
        User user = r.getUserId() != null ? userMapper.selectById(r.getUserId()) : null;
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setUserAvatar(user.getAvatar());
        }
        return vo;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new RuntimeException("请先登录");
        }
        User user = userMapper.selectByUsername(auth.getName());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }

    @Data
    public static class CreatePostDTO {
        private String title;
        private String content;
        private String images; // JSON 数组字符串
    }

    @Data
    public static class AddReplyDTO {
        private String content;
        private String images;
        private Long parentId;
    }

    @Data
    public static class PostVO {
        private Long id;
        private Long userId;
        private String username;
        private String userAvatar;
        private String title;
        private String content;
        private String images;
        private String status;
        private Integer replyCount;
        private LocalDateTime createTime;
    }

    @Data
    public static class ReplyVO {
        private Long id;
        private Long postId;
        private Long userId;
        private String username;
        private String userAvatar;
        private String content;
        private String images;
        private Long parentId;
        private LocalDateTime createTime;
    }
}
