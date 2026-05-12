package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("forum_replies")
public class ForumReply {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long userId;
    private String content;
    @TableField(insertStrategy = FieldStrategy.NOT_NULL) // 无图片时不插入该列，兼容旧表结构
    private String images;
    private Long parentId;

    private LocalDateTime createTime;
}
