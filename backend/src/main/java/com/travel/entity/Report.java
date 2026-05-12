package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reports")
public class Report {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reporterId;
    private String sourceType;  // attraction | forum
    private Long sourceId;      // comment id or forum_reply id
    private String reason;
    private String status;     // pending | processed | rejected
    private LocalDateTime createTime;
    private LocalDateTime processTime;
    private String processNote;
}
