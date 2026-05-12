package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("hotels")
public class Hotel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private String address;
    private String location;
    private Double latitude;
    private Double longitude;
    private String images;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
