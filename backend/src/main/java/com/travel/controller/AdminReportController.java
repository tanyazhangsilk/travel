package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.*;
import com.travel.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportMapper reportMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final ForumReplyMapper forumReplyMapper;
    private final AttractionMapper attractionMapper;
    private final ForumPostMapper forumPostMapper;

    /**
     * 分页查询举报列表
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sourceType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        if (status != null && !status.isEmpty()) wrapper.eq("status", status);
        if (sourceType != null && !sourceType.isEmpty()) wrapper.eq("source_type", sourceType);

        Page<Report> pageParam = new Page<>(page, size);
        Page<Report> pageResult = reportMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        data.put("total", pageResult.getTotal());
        return Result.success(data);
    }

    /**
     * 处理举报：删除评论并标记为已处理，或驳回举报
     */
    @PutMapping("/{id}/process")
    public Result<?> process(@PathVariable Long id,
                             @RequestParam String action,
                             @RequestParam(required = false) String processNote) {
        Report report = reportMapper.selectById(id);
        if (report == null) return Result.error("举报不存在");
        if (!"pending".equals(report.getStatus())) return Result.error("该举报已处理");

        if ("delete".equals(action)) {
            if ("attraction".equals(report.getSourceType())) {
                deleteCommentWithReplies(report.getSourceId());
            } else if ("forum".equals(report.getSourceType())) {
                deleteForumReplyWithChildren(report.getSourceId());
            }
            report.setStatus("processed");
        } else if ("reject".equals(action)) {
            report.setStatus("rejected");
        } else {
            return Result.error("无效操作");
        }

        report.setProcessTime(LocalDateTime.now());
        report.setProcessNote(processNote);
        reportMapper.updateById(report);
        return Result.success("处理完成");
    }

    /** 递归删除评论及其子回复（先删子再删父，避免外键约束） */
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

    private ReportVO toVO(Report r) {
        ReportVO vo = new ReportVO();
        vo.setId(r.getId());
        vo.setReporterId(r.getReporterId());
        vo.setSourceType(r.getSourceType());
        vo.setSourceId(r.getSourceId());
        vo.setReason(r.getReason());
        vo.setStatus(r.getStatus());
        vo.setCreateTime(r.getCreateTime());
        vo.setProcessTime(r.getProcessTime());
        vo.setProcessNote(r.getProcessNote());

        User reporter = userMapper.selectById(r.getReporterId());
        vo.setReporterName(reporter != null ? reporter.getUsername() : "-");

        if ("attraction".equals(r.getSourceType())) {
            Comment c = commentMapper.selectById(r.getSourceId());
            if (c != null) {
                vo.setContent(c.getContent());
                vo.setTargetUserId(c.getUserId());
                Attraction a = attractionMapper.selectById(c.getAttractionId());
                vo.setSourceName(a != null ? a.getName() : "-");
            } else {
                vo.setContent("(已删除)");
                vo.setSourceName("-");
            }
        } else if ("forum".equals(r.getSourceType())) {
            ForumReply fr = forumReplyMapper.selectById(r.getSourceId());
            if (fr != null) {
                vo.setContent(fr.getContent());
                vo.setTargetUserId(fr.getUserId());
                ForumPost p = forumPostMapper.selectById(fr.getPostId());
                vo.setSourceName(p != null ? p.getTitle() : "-");
            } else {
                vo.setContent("(已删除)");
                vo.setSourceName("-");
            }
        }

        if (vo.getTargetUserId() != null) {
            User target = userMapper.selectById(vo.getTargetUserId());
            vo.setTargetUserName(target != null ? target.getUsername() : "-");
        }

        return vo;
    }

    @Data
    public static class ReportVO {
        private Long id;
        private Long reporterId;
        private String reporterName;
        private String sourceType;
        private Long sourceId;
        private String sourceName;
        private String content;
        private Long targetUserId;
        private String targetUserName;
        private String reason;
        private String status;
        private LocalDateTime createTime;
        private LocalDateTime processTime;
        private String processNote;
    }
}
