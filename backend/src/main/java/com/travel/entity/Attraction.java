package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attractions")
public class Attraction {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String description;
    private String location;
    private Double latitude;   // 纬度，用于路线规划
    private Double longitude;  // 经度，用于路线规划
    private String category;   // nature, history, theme, beach
    private BigDecimal price;
    private String images; // JSON数组字符串
    private Integer sales; // 销量
    private String status; // active, inactive
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
