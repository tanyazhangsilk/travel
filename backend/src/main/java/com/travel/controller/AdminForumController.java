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
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/forum")
@RequiredArgsConstructor
public class AdminForumController {

    private final ForumPostMapper forumPostMapper;
    private final ForumReplyMapper forumReplyMapper;
    private final UserMapper userMapper;

    /**
     * 分页查询所有帖子（支持关键词、状态筛选）
     */
    @GetMapping("/posts")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        LambdaQueryWrapper<ForumPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ForumPost::getCreateTime);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(ForumPost::getTitle, keyword.trim())
                    .or().like(ForumPost::getContent, keyword.trim()));
        }
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(ForumPost::getStatus, status.trim());
        }

        Page<ForumPost> pageParam = new Page<>(page, size);
        Page<ForumPost> pageResult = forumPostMapper.selectPage(pageParam, wrapper);

        List<PostVO> voList = pageResult.getRecords().stream().map(this::toPostVO).collect(Collectors.toList());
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
     * 删除帖子（软删除：置为 deleted，用户端不再显示）
     */
    @DeleteMapping("/posts/{id}")
    public Result<?> delete(@PathVariable Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        post.setStatus("deleted");
        forumPostMapper.updateById(post);
        return Result.success("已删除", null);
    }

    /**
     * 恢复帖子（将 deleted 状态改回 normal）
     */
    @PutMapping("/posts/{id}/restore")
    public Result<?> restore(@PathVariable Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        post.setStatus("normal");
        forumPostMapper.updateById(post);
        return Result.success("已恢复", null);
    }

    /**
     * 获取帖子详情（管理员可查看已删除帖子）
     */
    @GetMapping("/posts/{id}")
    public Result<PostVO> getPost(@PathVariable Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        PostVO vo = toPostVO(post);
        long count = forumReplyMapper.selectCount(
                new LambdaQueryWrapper<ForumReply>().eq(ForumReply::getPostId, id));
        vo.setReplyCount((int) count);
        return Result.success(vo);
    }

    /**
     * 获取帖子下的全部回复（管理员管理评论用）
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
     * 管理员删除回复（删除不雅言论等）
     */
    @DeleteMapping("/replies/{id}")
    public Result<?> deleteReply(@PathVariable Long id) {
        ForumReply reply = forumReplyMapper.selectById(id);
        if (reply == null) {
            return Result.error("回复不存在");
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
