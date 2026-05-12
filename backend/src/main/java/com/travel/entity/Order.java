package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    private Long userId;
    private Long attractionId;
    private Long ticketId;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status; // pending, paid, completed, cancelled
    private String paymentStatus; // unpaid, paid, refunded
    private String refundStatus; // applying-申请中, refunded-已退款, rejected-已拒绝
    private LocalDateTime refundApplyTime;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
