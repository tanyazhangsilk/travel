package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("hotel_orders")
public class HotelOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long hotelId;
    private Long roomTypeId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer nights;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status;
    private String paymentStatus;
    private String refundStatus;  // applying-申请中, refunded-已退款, rejected-已拒绝
    private LocalDateTime refundApplyTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
