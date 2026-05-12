package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("suggestions")
public class Suggestion {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long attractionId;
    private String content;
    private String images; // 图片URLs，JSON数组
    private String status; // pending, processing, completed

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

