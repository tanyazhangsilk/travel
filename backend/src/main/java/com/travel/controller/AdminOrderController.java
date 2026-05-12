package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.common.Result;
import com.travel.entity.*;
import com.travel.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderMapper orderMapper;
    private final HotelOrderMapper hotelOrderMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;
    private final HotelMapper hotelMapper;
    private final RoomTypeMapper roomTypeMapper;

    /**
     * 分页查询订单（支持订单类型：全部/景区门票/酒店、订单号、状态筛选）
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false, defaultValue = "all") String orderType,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, name = "refundStatus") String refundStatusParam,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        List<UnifiedOrderVO> list = new ArrayList<>();
        long total;

        if ("hotel".equalsIgnoreCase(orderType != null ? orderType.trim() : "")) {
            // 仅酒店订单
            LambdaQueryWrapper<HotelOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(HotelOrder::getCreateTime);
            if (orderNo != null && !orderNo.trim().isEmpty()) {
                wrapper.like(HotelOrder::getOrderNo, orderNo.trim());
            }
            if (status != null && !status.trim().isEmpty()) {
                wrapper.eq(HotelOrder::getStatus, status.trim());
            }
            Page<HotelOrder> pageParam = new Page<>(page, size);
            Page<HotelOrder> pageResult = hotelOrderMapper.selectPage(pageParam, wrapper);
            for (HotelOrder o : pageResult.getRecords()) {
                list.add(toHotelOrderVO(o));
            }
            total = pageResult.getTotal();
        } else if ("attraction".equalsIgnoreCase(orderType != null ? orderType.trim() : "")) {
            // 仅景区门票订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(Order::getCreateTime);
            if (orderNo != null && !orderNo.trim().isEmpty()) {
                wrapper.like(Order::getOrderNo, orderNo.trim());
            }
            if (status != null && !status.trim().isEmpty()) {
                wrapper.eq(Order::getStatus, status.trim());
            }
            if (refundStatusParam != null && !refundStatusParam.trim().isEmpty()) {
                wrapper.eq(Order::getRefundStatus, refundStatusParam.trim());
            }
            Page<Order> pageParam = new Page<>(page, size);
            Page<Order> pageResult = orderMapper.selectPage(pageParam, wrapper);
            for (Order o : pageResult.getRecords()) {
                list.add(toAttractionOrderVO(o));
            }
            total = pageResult.getTotal();
        } else {
            // 全部：合并两种订单
            List<UnifiedOrderVO> merged = new ArrayList<>();
            LambdaQueryWrapper<Order> ow = new LambdaQueryWrapper<>();
            ow.orderByDesc(Order::getCreateTime);
            if (orderNo != null && !orderNo.trim().isEmpty()) ow.like(Order::getOrderNo, orderNo.trim());
            if (status != null && !status.trim().isEmpty()) ow.eq(Order::getStatus, status.trim());
            if (refundStatusParam != null && !refundStatusParam.trim().isEmpty()) ow.eq(Order::getRefundStatus, refundStatusParam.trim());
            List<Order> orders = orderMapper.selectList(ow);
            for (Order o : orders) merged.add(toAttractionOrderVO(o));

            LambdaQueryWrapper<HotelOrder> hw = new LambdaQueryWrapper<>();
            hw.orderByDesc(HotelOrder::getCreateTime);
            if (orderNo != null && !orderNo.trim().isEmpty()) hw.like(HotelOrder::getOrderNo, orderNo.trim());
            if (status != null && !status.trim().isEmpty()) hw.eq(HotelOrder::getStatus, status.trim());
            List<HotelOrder> hotelOrders = hotelOrderMapper.selectList(hw);
            for (HotelOrder o : hotelOrders) merged.add(toHotelOrderVO(o));

            merged.sort((a, b) -> {
                LocalDateTime ta = a.getCreateTime() != null ? a.getCreateTime() : LocalDateTime.MIN;
                LocalDateTime tb = b.getCreateTime() != null ? b.getCreateTime() : LocalDateTime.MIN;
                return tb.compareTo(ta);
            });
            total = merged.size();
            int from = (page - 1) * size;
            int to = Math.min(from + size, merged.size());
            list = merged.subList(from, to);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        return Result.success(data);
    }

    /**
     * 管理员手动修改订单（异常订单修正：状态、支付状态、数量、总价等）
     * orderType: attraction 景区门票 | hotel 酒店，默认 attraction
     */
    @PutMapping("/{id}")
    public Result<UnifiedOrderVO> update(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "attraction") String orderType,
            @RequestBody UpdateOrderDTO dto) {
        if ("hotel".equalsIgnoreCase(orderType)) {
            HotelOrder order = hotelOrderMapper.selectById(id);
            if (order == null) return Result.error("订单不存在");
            if (dto.getStatus() != null) order.setStatus(dto.getStatus());
            if (dto.getPaymentStatus() != null) order.setPaymentStatus(dto.getPaymentStatus());
            if (dto.getQuantity() != null && dto.getQuantity() > 0) order.setQuantity(dto.getQuantity());
            if (dto.getTotalPrice() != null && dto.getTotalPrice().compareTo(BigDecimal.ZERO) >= 0) order.setTotalPrice(dto.getTotalPrice());
            order.setUpdateTime(LocalDateTime.now());
            hotelOrderMapper.updateById(order);
            Hotel h = hotelMapper.selectById(order.getHotelId());
            RoomType rt = roomTypeMapper.selectById(order.getRoomTypeId());
            return Result.success("修改成功", toHotelOrderVO(order));
        }
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (dto.getStatus() != null) {
            order.setStatus(dto.getStatus());
        }
        if (dto.getPaymentStatus() != null) {
            order.setPaymentStatus(dto.getPaymentStatus());
        }
        if (dto.getQuantity() != null && dto.getQuantity() > 0) {
            order.setQuantity(dto.getQuantity());
        }
        if (dto.getTotalPrice() != null && dto.getTotalPrice().compareTo(BigDecimal.ZERO) >= 0) {
            order.setTotalPrice(dto.getTotalPrice());
        }
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("修改成功", toAttractionOrderVO(order));
    }

    /**
     * 处理退款：将已支付订单置为已退款（仅景区门票订单）
     */
    @PutMapping("/{id}/refund")
    public Result<?> refund(@PathVariable Long id, @RequestParam(required = false, defaultValue = "attraction") String orderType) {
        if ("hotel".equalsIgnoreCase(orderType)) {
            HotelOrder order = hotelOrderMapper.selectById(id);
            if (order == null) return Result.error("订单不存在");
            if (!"paid".equals(order.getStatus())) return Result.error("仅已支付订单可处理退款");
            order.setStatus("cancelled");
            order.setPaymentStatus("refunded");
            order.setUpdateTime(LocalDateTime.now());
            hotelOrderMapper.updateById(order);
            return Result.success("退款已处理", null);
        }
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!"paid".equals(order.getStatus())) {
            return Result.error("仅已支付订单可处理退款");
        }
        order.setStatus("cancelled");
        order.setPaymentStatus("refunded");
        order.setRefundStatus("refunded");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("退款已处理", null);
    }

    /**
     * 同意用户的退款申请（支持景区门票和酒店订单）
     */
    @PutMapping("/{id}/refund-approve")
    public Result<?> refundApprove(@PathVariable Long id, @RequestParam(required = false, defaultValue = "attraction") String orderType) {
        if ("hotel".equalsIgnoreCase(orderType)) {
            HotelOrder order = hotelOrderMapper.selectById(id);
            if (order == null) return Result.error("订单不存在");
            if (!"applying".equals(order.getRefundStatus())) return Result.error("仅退款申请中的订单可同意退款");
            order.setStatus("cancelled");
            order.setPaymentStatus("refunded");
            order.setRefundStatus("refunded");
            order.setUpdateTime(LocalDateTime.now());
            hotelOrderMapper.updateById(order);
            return Result.success("已同意退款", null);
        }
        Order order = orderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (!"applying".equals(order.getRefundStatus())) return Result.error("仅退款申请中的订单可同意退款");
        order.setStatus("cancelled");
        order.setPaymentStatus("refunded");
        order.setRefundStatus("refunded");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("已同意退款", null);
    }

    /**
     * 拒绝用户的退款申请（支持景区门票和酒店订单）
     */
    @PutMapping("/{id}/refund-reject")
    public Result<?> refundReject(@PathVariable Long id, @RequestParam(required = false, defaultValue = "attraction") String orderType) {
        if ("hotel".equalsIgnoreCase(orderType)) {
            HotelOrder order = hotelOrderMapper.selectById(id);
            if (order == null) return Result.error("订单不存在");
            if (!"applying".equals(order.getRefundStatus())) return Result.error("仅退款申请中的订单可拒绝");
            order.setRefundStatus("rejected");
            order.setUpdateTime(LocalDateTime.now());
            hotelOrderMapper.updateById(order);
            return Result.success("已拒绝退款申请", null);
        }
        Order order = orderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (!"applying".equals(order.getRefundStatus())) return Result.error("仅退款申请中的订单可拒绝");
        order.setRefundStatus("rejected");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("已拒绝退款申请", null);
    }

    private UnifiedOrderVO toAttractionOrderVO(Order o) {
        UnifiedOrderVO vo = new UnifiedOrderVO();
        vo.setOrderType("attraction");
        vo.setId(o.getId());
        vo.setOrderNo(o.getOrderNo());
        vo.setUserId(o.getUserId());
        vo.setAttractionId(o.getAttractionId());
        vo.setQuantity(o.getQuantity());
        vo.setTotalPrice(o.getTotalPrice());
        vo.setStatus(o.getStatus());
        vo.setPaymentStatus(o.getPaymentStatus());
        vo.setRefundStatus(o.getRefundStatus());
        vo.setRefundApplyTime(o.getRefundApplyTime());
        vo.setCreateTime(o.getCreateTime());
        vo.setUpdateTime(o.getUpdateTime());

        User user = o.getUserId() != null ? userMapper.selectById(o.getUserId()) : null;
        vo.setUsername(user != null ? user.getUsername() : null);

        Attraction a = o.getAttractionId() != null ? attractionMapper.selectById(o.getAttractionId()) : null;
        if (a != null) {
            vo.setAttractionName(a.getName());
            vo.setAttractionLocation(a.getLocation());
            vo.setAttractionImage(extractFirstImage(a.getImages()));
        }
        return vo;
    }

    private UnifiedOrderVO toHotelOrderVO(HotelOrder o) {
        UnifiedOrderVO vo = new UnifiedOrderVO();
        vo.setOrderType("hotel");
        vo.setId(o.getId());
        vo.setOrderNo(o.getOrderNo());
        vo.setUserId(o.getUserId());
        vo.setTotalPrice(o.getTotalPrice());
        vo.setStatus(o.getStatus());
        vo.setPaymentStatus(o.getPaymentStatus());
        vo.setCreateTime(o.getCreateTime());
        vo.setUpdateTime(o.getUpdateTime());
        vo.setQuantity(o.getQuantity());
        User user = o.getUserId() != null ? userMapper.selectById(o.getUserId()) : null;
        vo.setUsername(user != null ? user.getUsername() : null);
        Hotel h = hotelMapper.selectById(o.getHotelId());
        RoomType rt = roomTypeMapper.selectById(o.getRoomTypeId());
        vo.setHotelName(h != null ? h.getName() : "-");
        vo.setRoomTypeName(rt != null ? rt.getName() : "-");
        vo.setCheckInDate(o.getCheckInDate());
        vo.setCheckOutDate(o.getCheckOutDate());
        vo.setNights(o.getNights());
        vo.setRefundStatus(o.getRefundStatus());
        vo.setRefundApplyTime(o.getRefundApplyTime());
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    @Data
    public static class UpdateOrderDTO {
        private String status;       // pending, paid, completed, cancelled
        private String paymentStatus; // unpaid, paid, refunded
        private Integer quantity;
        private BigDecimal totalPrice;
    }

    @Data
    public static class UnifiedOrderVO {
        private String orderType; // attraction | hotel
        private Long id;
        private String orderNo;
        private Long userId;
        private String username;
        // 景区门票
        private Long attractionId;
        private String attractionName;
        private String attractionLocation;
        private String attractionImage;
        private String refundStatus;
        private LocalDateTime refundApplyTime;
        // 酒店
        private Long hotelId;
        private String hotelName;
        private String roomTypeName;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private Integer nights;
        // 通用
        private Integer quantity;
        private BigDecimal totalPrice;
        private String status;
        private String paymentStatus;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
