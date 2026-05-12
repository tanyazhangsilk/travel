package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("comments")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long attractionId;
    private String content;
    /**
     * 评论图片 URLs，JSON 数组字符串
     */
    private String images;
    private Long parentId;

    private LocalDateTime createTime;
}

