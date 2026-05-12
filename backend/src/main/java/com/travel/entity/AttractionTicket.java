package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attraction_tickets")
public class AttractionTicket {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long attractionId;
    private String name;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String description;
    private Integer sortOrder;
    private String status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
