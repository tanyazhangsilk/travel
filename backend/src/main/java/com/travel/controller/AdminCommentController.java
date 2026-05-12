package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.Comment;
import com.travel.entity.ForumPost;
import com.travel.entity.ForumReply;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.CommentMapper;
import com.travel.mapper.ForumPostMapper;
import com.travel.mapper.ForumReplyMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentMapper commentMapper;
    private final ForumReplyMapper forumReplyMapper;
    private final ForumPostMapper forumPostMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;

    /** sourceType: all-全部, attraction-景点评论, forum-论坛回复 */
    private static final int FETCH_LIMIT = 2000;

    /**
     * 分页查询所有评论（景点评论 + 论坛回复，支持用户、来源筛选）
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long attractionId,
            @RequestParam(required = false) String sourceType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        String st = (sourceType == null || sourceType.isEmpty()) ? "all" : sourceType;

        if ("attraction".equals(st)) {
            return listAttractionOnly(username, attractionId, page, size);
        }
        if ("forum".equals(st)) {
            return listForumOnly(username, page, size);
        }
        return listMerged(username, attractionId, page, size);
    }

    private Result<Map<String, Object>> listAttractionOnly(String username, Long attractionId, int page, int size) {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        if (attractionId != null) wrapper.eq("attraction_id", attractionId);
        if (username != null && !username.trim().isEmpty()) {
            User u = userMapper.selectByUsername(username.trim());
            wrapper.eq("user_id", u != null ? u.getId() : -1);
        }
        Page<Comment> pageParam = new Page<>(page, size);
        Page<Comment> pageResult = commentMapper.selectPage(pageParam, wrapper);
        List<CommentVO> list = pageResult.getRecords().stream().map(this::toCommentVO).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    private Result<Map<String, Object>> listForumOnly(String username, int page, int size) {
        QueryWrapper<ForumReply> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        if (username != null && !username.trim().isEmpty()) {
            User u = userMapper.selectByUsername(username.trim());
            wrapper.eq("user_id", u != null ? u.getId() : -1);
        }
        Page<ForumReply> pageParam = new Page<>(page, size);
        Page<ForumReply> pageResult = forumReplyMapper.selectPage(pageParam, wrapper);
        List<CommentVO> list = pageResult.getRecords().stream().map(this::toForumReplyVO).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    private Result<Map<String, Object>> listMerged(String username, Long attractionId, int page, int size) {
        QueryWrapper<Comment> cw = new QueryWrapper<>();
        cw.orderByDesc("create_time").last("LIMIT " + FETCH_LIMIT);
        if (attractionId != null) cw.eq("attraction_id", attractionId);
        if (username != null && !username.trim().isEmpty()) {
            User u = userMapper.selectByUsername(username.trim());
            cw.eq("user_id", u != null ? u.getId() : -1);
        }
        List<Comment> comments = commentMapper.selectList(cw);

        QueryWrapper<ForumReply> rw = new QueryWrapper<>();
        rw.orderByDesc("create_time").last("LIMIT " + FETCH_LIMIT);
        if (username != null && !username.trim().isEmpty()) {
            User u = userMapper.selectByUsername(username.trim());
            rw.eq("user_id", u != null ? u.getId() : -1);
        }
        List<ForumReply> replies = forumReplyMapper.selectList(rw);

        List<CommentVO> merged = new ArrayList<>();
        for (Comment c : comments) merged.add(toCommentVO(c));
        for (ForumReply r : replies) merged.add(toForumReplyVO(r));
        merged.sort((a, b) -> (b.getCreateTime() == null ? LocalDateTime.MIN : b.getCreateTime())
                .compareTo(a.getCreateTime() == null ? LocalDateTime.MIN : a.getCreateTime()));

        long total = merged.size();
        int from = (page - 1) * size;
        int to = Math.min(from + size, merged.size());
        List<CommentVO> pageList = from < merged.size() ? merged.subList(from, to) : Collections.emptyList();

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageList);
        data.put("total", total);
        return Result.success(data);
    }

    /**
     * 删除评论（sourceType: attraction 或 forum），递归删除子评论/回复以满足外键约束
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, @RequestParam(required = false) String sourceType) {
        String st = (sourceType == null || sourceType.isEmpty()) ? "attraction" : sourceType;
        if ("forum".equals(st)) {
            ForumReply reply = forumReplyMapper.selectById(id);
            if (reply == null) return Result.error("回复不存在");
            deleteForumReplyWithChildren(id);
            return Result.success("删除成功", null);
        }
        Comment comment = commentMapper.selectById(id);
        if (comment == null) return Result.error("评论不存在");
        deleteCommentWithReplies(id);
        return Result.success("删除成功", null);
    }

    /** 递归删除评论及其子回复 */
    private void deleteCommentWithReplies(Long commentId) {
        List<Comment> children = commentMapper.selectList(new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, commentId));
        for (Comment child : children) {
            deleteCommentWithReplies(child.getId());
        }
        commentMapper.deleteById(commentId);
    }

    /** 递归删除论坛回复及其子回复 */
    private void deleteForumReplyWithChildren(Long replyId) {
        List<ForumReply> children = forumReplyMapper.selectList(new LambdaQueryWrapper<ForumReply>().eq(ForumReply::getParentId, replyId));
        for (ForumReply child : children) {
            deleteForumReplyWithChildren(child.getId());
        }
        forumReplyMapper.deleteById(replyId);
    }

    private CommentVO toCommentVO(Comment c) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setUserId(c.getUserId());
        vo.setSourceType("attraction");
        vo.setContent(c.getContent());
        vo.setImages(c.getImages());
        vo.setParentId(c.getParentId());
        vo.setCreateTime(c.getCreateTime());
        User user = userMapper.selectById(c.getUserId());
        vo.setUsername(user != null ? user.getUsername() : "-");
        Attraction a = attractionMapper.selectById(c.getAttractionId());
        vo.setSourceName(a != null ? a.getName() : "-");
        return vo;
    }

    private CommentVO toForumReplyVO(ForumReply r) {
        CommentVO vo = new CommentVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setSourceType("forum");
        vo.setContent(r.getContent());
        vo.setImages(r.getImages());
        vo.setParentId(r.getParentId());
        vo.setCreateTime(r.getCreateTime());
        User user = userMapper.selectById(r.getUserId());
        vo.setUsername(user != null ? user.getUsername() : "-");
        ForumPost p = forumPostMapper.selectById(r.getPostId());
        vo.setSourceName(p != null ? p.getTitle() : "-");
        return vo;
    }

    @Data
    public static class CommentVO {
        private Long id;
        private Long userId;
        private String sourceType;  // attraction | forum
        private String sourceName; // 景点名 | 帖子标题
        private String content;
        private String images;
        private Long parentId;
        private LocalDateTime createTime;
        private String username;
    }
}
