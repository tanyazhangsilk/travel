package com.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.travel.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 按景点统计门票预订数量，返回前5名（仅统计已支付/已完成的订单）
     */
    @Select("SELECT attraction_id AS attractionId, SUM(quantity) AS total " +
            "FROM orders " +
            "WHERE status IN ('paid', 'completed') AND payment_status = 'paid' " +
            "GROUP BY attraction_id ORDER BY total DESC LIMIT 5")
    List<Map<String, Object>> selectTopByBookingCount();

    /**
     * 按月份统计订单数（近6个月，仅统计已支付/已完成）
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS monthKey, COUNT(*) AS orderCount " +
            "FROM orders WHERE status IN ('paid', 'completed') AND payment_status = 'paid' " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY monthKey ASC")
    List<Map<String, Object>> selectOrderCountByMonth();

    /**
     * 按景点统计真实订单销量与收入（仅已支付/已完成订单），用于真实数据展示
     * 返回：name, sales(门票销量=quantity之和), revenue(预估收入=total_price之和)
     */
    @Select("SELECT a.name AS name, COALESCE(SUM(o.quantity), 0) AS sales, COALESCE(SUM(o.total_price), 0) AS revenue " +
            "FROM orders o " +
            "INNER JOIN attractions a ON o.attraction_id = a.id " +
            "WHERE o.status IN ('paid', 'completed') AND o.payment_status = 'paid' " +
            "GROUP BY o.attraction_id, a.name " +
            "ORDER BY sales DESC LIMIT 6")
    List<Map<String, Object>> selectTopAttractionsByRealOrders();
}
