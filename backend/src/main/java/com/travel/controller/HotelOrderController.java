package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.*;
import com.travel.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/hotel-orders")
@RequiredArgsConstructor
public class HotelOrderController {

    private final HotelOrderMapper hotelOrderMapper;
    private final HotelMapper hotelMapper;
    private final RoomTypeMapper roomTypeMapper;
    private final UserMapper userMapper;

    @PostMapping
    public Result<HotelOrderVO> createOrder(@RequestBody CreateHotelOrderDTO dto) {
        User current = getCurrentUser();
        Hotel hotel = hotelMapper.selectById(dto.getHotelId());
        if (hotel == null) return Result.error("酒店不存在");
        RoomType roomType = roomTypeMapper.selectById(dto.getRoomTypeId());
        if (roomType == null) return Result.error("房型不存在");
        if (!roomType.getHotelId().equals(hotel.getId())) return Result.error("房型与酒店不匹配");
        if (dto.getCheckInDate() == null || dto.getCheckOutDate() == null)
            return Result.error("请选择入住和退房日期");
        LocalDate checkIn = LocalDate.parse(dto.getCheckInDate());
        LocalDate checkOut = LocalDate.parse(dto.getCheckOutDate());
        if (!checkOut.isAfter(checkIn)) return Result.error("退房日期须晚于入住日期");
        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        int qty = dto.getQuantity() != null && dto.getQuantity() > 0 ? Math.min(dto.getQuantity(), 5) : 1;

        BigDecimal unitPrice = roomType.getPrice() != null ? roomType.getPrice() : BigDecimal.ZERO;
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(nights)).multiply(BigDecimal.valueOf(qty));

        HotelOrder order = new HotelOrder();
        order.setUserId(current.getId());
        order.setHotelId(hotel.getId());
        order.setRoomTypeId(roomType.getId());
        order.setCheckInDate(checkIn);
        order.setCheckOutDate(checkOut);
        order.setNights(nights);
        order.setQuantity(qty);
        order.setTotalPrice(totalPrice);
        order.setOrderNo("HO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + (new Random().nextInt(9000) + 1000));
        order.setStatus("pending");
        order.setPaymentStatus("unpaid");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        hotelOrderMapper.insert(order);

        HotelOrderVO vo = toVO(order, hotel, roomType);
        return Result.success("预订成功", vo);
    }

    @GetMapping
    public Result<List<HotelOrderVO>> myOrders(@RequestParam(defaultValue = "all") String status) {
        User current = getCurrentUser();
        QueryWrapper<HotelOrder> q = new QueryWrapper<>();
        q.eq("user_id", current.getId()).orderByDesc("create_time");
        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status.trim())) {
            if ("refunded".equalsIgnoreCase(status.trim())) {
                q.eq("payment_status", "refunded");
            } else {
                q.eq("status", status.trim());
            }
        }
        List<HotelOrder> list = hotelOrderMapper.selectList(q);
        List<HotelOrderVO> voList = new ArrayList<>();
        for (HotelOrder o : list) {
            Hotel h = hotelMapper.selectById(o.getHotelId());
            RoomType rt = roomTypeMapper.selectById(o.getRoomTypeId());
            voList.add(toVO(o, h, rt));
        }
        return Result.success(voList);
    }

    @PutMapping("/{id}/pay")
    public Result<?> pay(@PathVariable Long id) {
        User current = getCurrentUser();
        HotelOrder order = hotelOrderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (!order.getUserId().equals(current.getId())) return Result.error("无权操作");
        if (!"pending".equals(order.getStatus())) return Result.error("订单状态不允许支付");
        order.setStatus("paid");
        order.setPaymentStatus("paid");
        order.setUpdateTime(LocalDateTime.now());
        hotelOrderMapper.updateById(order);
        return Result.success("支付成功");
    }

    /**
     * 用户申请退款（仅已支付且未申请过退款的订单）
     */
    @PutMapping("/{id}/refund/apply")
    public Result<?> applyRefund(@PathVariable Long id) {
        User current = getCurrentUser();
        HotelOrder order = hotelOrderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (!order.getUserId().equals(current.getId())) return Result.error("无权操作");
        if (!"paid".equals(order.getStatus())) return Result.error("仅已支付订单可申请退款");
        if (order.getRefundStatus() != null) {
            if ("applying".equals(order.getRefundStatus())) return Result.error("已提交过退款申请，请等待处理");
            if ("refunded".equals(order.getRefundStatus())) return Result.error("该订单已退款");
            if ("rejected".equals(order.getRefundStatus())) return Result.error("该退款申请已被拒绝");
        }
        order.setRefundStatus("applying");
        order.setRefundApplyTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        hotelOrderMapper.updateById(order);
        return Result.success("退款申请已提交，请等待审核", null);
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) {
        User current = getCurrentUser();
        HotelOrder order = hotelOrderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (!order.getUserId().equals(current.getId())) return Result.error("无权操作");
        if (!"pending".equals(order.getStatus())) return Result.error("仅待支付订单可取消");
        order.setStatus("cancelled");
        order.setUpdateTime(LocalDateTime.now());
        hotelOrderMapper.updateById(order);
        return Result.success("已取消");
    }

    private HotelOrderVO toVO(HotelOrder o, Hotel h, RoomType rt) {
        HotelOrderVO vo = new HotelOrderVO();
        vo.setId(o.getId());
        vo.setOrderNo(o.getOrderNo());
        vo.setHotelId(o.getHotelId());
        vo.setHotelName(h != null ? h.getName() : "-");
        vo.setRoomTypeId(o.getRoomTypeId());
        vo.setRoomTypeName(rt != null ? rt.getName() : "-");
        vo.setCheckInDate(o.getCheckInDate());
        vo.setCheckOutDate(o.getCheckOutDate());
        vo.setNights(o.getNights());
        vo.setQuantity(o.getQuantity());
        vo.setTotalPrice(o.getTotalPrice());
        vo.setStatus(o.getStatus());
        vo.setPaymentStatus(o.getPaymentStatus());
        vo.setRefundStatus(o.getRefundStatus());
        vo.setRefundApplyTime(o.getRefundApplyTime());
        vo.setCreateTime(o.getCreateTime());
        return vo;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) throw new RuntimeException("未登录");
        User user = userMapper.selectByUsername(auth.getName());
        if (user == null) throw new RuntimeException("用户不存在");
        return user;
    }

    @Data
    public static class CreateHotelOrderDTO {
        private Long hotelId;
        private Long roomTypeId;
        private String checkInDate;
        private String checkOutDate;
        private Integer quantity;
    }

    @Data
    public static class HotelOrderVO {
        private Long id;
        private String orderNo;
        private Long hotelId;
        private String hotelName;
        private Long roomTypeId;
        private String roomTypeName;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private Integer nights;
        private Integer quantity;
        private BigDecimal totalPrice;
        private String status;
        private String paymentStatus;
        private String refundStatus;
        private LocalDateTime refundApplyTime;
        private LocalDateTime createTime;
    }
}
