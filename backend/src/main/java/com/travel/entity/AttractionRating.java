package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attraction_ratings")
public class AttractionRating {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long attractionId;
    private BigDecimal score;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
