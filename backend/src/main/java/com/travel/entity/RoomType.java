package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("room_types")
public class RoomType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long hotelId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String images;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
