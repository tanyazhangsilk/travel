package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Attraction;
import com.travel.entity.AttractionTicket;
import com.travel.entity.Order;
import com.travel.entity.User;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.AttractionTicketMapper;
import com.travel.mapper.OrderMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderMapper orderMapper;
    private final AttractionMapper attractionMapper;
    private final AttractionTicketMapper ticketMapper;
    private final UserMapper userMapper;

    /**
     * 创建订单（预订门票）
     */
    @PostMapping
    public Result<OrderVO> createOrder(@RequestBody CreateOrderDTO dto) {
        User current = getCurrentUser();
        Attraction attraction = attractionMapper.selectById(dto.getAttractionId());
        if (attraction == null) {
            return Result.error("景点不存在");
        }
        if (dto.getQuantity() == null || dto.getQuantity() < 1 || dto.getQuantity() > 10) {
            return Result.error("数量需为 1～10");
        }

        BigDecimal unitPrice;
        Long ticketId = dto.getTicketId();
        if (ticketId != null) {
            AttractionTicket ticket = ticketMapper.selectById(ticketId);
            if (ticket == null || !ticket.getAttractionId().equals(attraction.getId())) {
                return Result.error("门票不存在或不属于该景点");
            }
            unitPrice = ticket.getPrice() != null ? ticket.getPrice() : BigDecimal.ZERO;
        } else {
            unitPrice = attraction.getPrice() != null ? attraction.getPrice() : BigDecimal.ZERO;
        }
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(dto.getQuantity()));

        Order order = new Order();
        order.setUserId(current.getId());
        order.setAttractionId(attraction.getId());
        order.setTicketId(ticketId);
        order.setQuantity(dto.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setOrderNo(generateOrderNo());
        order.setStatus("pending");
        order.setPaymentStatus("unpaid");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        orderMapper.insert(order);

        OrderVO vo = toVO(order, attraction);
        return Result.success("订单创建成功", vo);
    }

    /**
     * 我的订单列表（支持按状态筛选）
     */
    @GetMapping
    public Result<List<OrderVO>> listMyOrders(@RequestParam(required = false, defaultValue = "all") String status) {
        User current = getCurrentUser();
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", current.getId())
               .orderByDesc("create_time");

        if (status != null && !"all".equalsIgnoreCase(status.trim())) {
            if ("refunded".equalsIgnoreCase(status.trim())) {
                wrapper.eq("payment_status", "refunded");
            } else if ("paid".equalsIgnoreCase(status.trim())) {
                wrapper.eq("status", "paid").eq("payment_status", "paid");
            } else {
                wrapper.eq("status", status.trim());
            }
        }

        List<Order> list = orderMapper.selectList(wrapper);
        List<OrderVO> voList = new ArrayList<>();
        for (Order o : list) {
            Attraction a = attractionMapper.selectById(o.getAttractionId());
            voList.add(toVO(o, a));
        }
        return Result.success(voList);
    }

    /**
     * 取消订单（仅待支付）
     */
    @PutMapping("/{id}/cancel")
    public Result<?> cancelOrder(@PathVariable Long id) {
        User current = getCurrentUser();
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(current.getId())) {
            return Result.error("无权操作");
        }
        if (!"pending".equals(order.getStatus())) {
            return Result.error("仅待支付订单可取消");
        }
        order.setStatus("cancelled");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("已取消订单", null);
    }

    /**
     * 支付订单（模拟支付，仅待支付）
     */
    @PutMapping("/{id}/pay")
    public Result<?> payOrder(@PathVariable Long id) {
        User current = getCurrentUser();
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(current.getId())) {
            return Result.error("无权操作");
        }
        if (!"pending".equals(order.getStatus())) {
            return Result.error("订单状态不允许支付");
        }
        order.setStatus("paid");
        order.setPaymentStatus("paid");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("支付成功", null);
    }

    /**
     * 确认完成（已支付订单可确认完成）
     */
    @PutMapping("/{id}/complete")
    public Result<?> completeOrder(@PathVariable Long id) {
        User current = getCurrentUser();
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(current.getId())) {
            return Result.error("无权操作");
        }
        if (!"paid".equals(order.getStatus())) {
            return Result.error("仅已支付订单可确认完成");
        }
        order.setStatus("completed");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("已完成", null);
    }

    /**
     * 用户申请退款（仅已支付且未申请过退款的订单）
     */
    @PutMapping("/{id}/refund/apply")
    public Result<?> applyRefund(@PathVariable Long id) {
        User current = getCurrentUser();
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(current.getId())) {
            return Result.error("无权操作");
        }
        if (!"paid".equals(order.getStatus())) {
            return Result.error("仅已支付订单可申请退款");
        }
        if (order.getRefundStatus() != null) {
            if ("applying".equals(order.getRefundStatus())) {
                return Result.error("已提交过退款申请，请等待处理");
            }
            if ("refunded".equals(order.getRefundStatus())) {
                return Result.error("该订单已退款");
            }
            if ("rejected".equals(order.getRefundStatus())) {
                return Result.error("该退款申请已被拒绝");
            }
        }
        order.setRefundStatus("applying");
        order.setRefundApplyTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("退款申请已提交，请等待审核", null);
    }

    private OrderVO toVO(Order o, Attraction a) {
        OrderVO vo = new OrderVO();
        vo.setId(o.getId());
        vo.setOrderNo(o.getOrderNo());
        vo.setUserId(o.getUserId());
        vo.setAttractionId(o.getAttractionId());
        vo.setTicketId(o.getTicketId());
        vo.setQuantity(o.getQuantity());
        vo.setTotalPrice(o.getTotalPrice());
        vo.setStatus(o.getStatus());
        vo.setPaymentStatus(o.getPaymentStatus());
        vo.setRefundStatus(o.getRefundStatus());
        vo.setRefundApplyTime(o.getRefundApplyTime());
        vo.setCreateTime(o.getCreateTime());
        vo.setUpdateTime(o.getUpdateTime());
        if (a != null) {
            vo.setAttractionName(a.getName());
            vo.setAttractionLocation(a.getLocation());
            vo.setAttractionImage(extractFirstImage(a.getImages()));
        }
        if (o.getTicketId() != null) {
            AttractionTicket t = ticketMapper.selectById(o.getTicketId());
            if (t != null) vo.setTicketName(t.getName());
        }
        return vo;
    }

    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) return null;
        String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = cleaned.split(",");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int r = new Random().nextInt(9000) + 1000;
        return "ORD" + time + r;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("未登录或登录已过期");
        }
        String username = authentication.getName();
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user;
    }

    @Data
    public static class CreateOrderDTO {
        private Long attractionId;
        private Long ticketId;
        private Integer quantity;
    }

    @Data
    public static class OrderVO {
        private Long id;
        private String orderNo;
        private Long userId;
        private Long attractionId;
        private Long ticketId;
        private String ticketName;
        private String attractionName;
        private String attractionLocation;
        private String attractionImage;
        private Integer quantity;
        private BigDecimal totalPrice;
        private String status;
        private String paymentStatus;
        private String refundStatus;
        private LocalDateTime refundApplyTime;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
