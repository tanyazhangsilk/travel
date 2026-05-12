package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("suppliers")
public class Supplier {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String supplierType; // hotel, attraction
    private String supplierName;
    private String email;
    private String workLocation;
    private String contactPerson;
    private String contactPhone;
    private String auditStatus; // pending, approved, rejected
    private String supplierStatus; // inactive, active
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
