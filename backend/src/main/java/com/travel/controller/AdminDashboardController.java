package com.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.travel.common.Result;
import com.travel.entity.Order;
import com.travel.mapper.AttractionMapper;
import com.travel.mapper.OrderMapper;
import com.travel.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AttractionMapper attractionMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    /**
     * 数据概览（支持真实数据与模拟数据切换）
     * @param useSimulated true=模拟数据，false或不传=真实数据
     */
    @GetMapping
    public Result<DashboardVO> getDashboard(@RequestParam(defaultValue = "false") Boolean useSimulated) {
        if (Boolean.TRUE.equals(useSimulated)) {
            return Result.success(buildSimulatedData());
        }
        return Result.success(buildRealData());
    }

    private DashboardVO buildRealData() {
        DashboardVO vo = new DashboardVO();
        vo.setAttractionCount(attractionMapper.selectCount(null).intValue());
        vo.setOrderCount(orderMapper.selectCount(null).intValue());
        vo.setUserCount(userMapper.selectCount(null).intValue());

        List<Order> paidOrders = orderMapper.selectList(
                new QueryWrapper<Order>().in("status", "paid", "completed").eq("payment_status", "paid"));
        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalRevenue(totalRevenue);

        // 真实数据：从订单表聚合销量与收入（非景点表的模拟销量）
        List<Map<String, Object>> orderStats = orderMapper.selectTopAttractionsByRealOrders();
        List<TopAttractionVO> topAttractions = new ArrayList<>();
        List<String> chartNames = new ArrayList<>();
        List<Integer> chartSales = new ArrayList<>();
        for (Map<String, Object> row : orderStats) {
            TopAttractionVO t = new TopAttractionVO();
            t.setName((String) row.get("name"));
            Number salesNum = (Number) row.get("sales");
            t.setSales(salesNum != null ? salesNum.intValue() : 0);
            Object rev = row.get("revenue");
            t.setRevenue(rev instanceof BigDecimal ? (BigDecimal) rev : new BigDecimal(rev != null ? rev.toString() : "0"));
            topAttractions.add(t);
            chartNames.add(t.getName());
            chartSales.add(t.getSales());
        }
        vo.setTopAttractions(topAttractions.size() > 5 ? topAttractions.subList(0, 5) : topAttractions);

        Map<String, Object> realSalesChart = new HashMap<>();
        realSalesChart.put("xData", chartNames);
        realSalesChart.put("yData", chartSales);
        vo.setSalesChart(realSalesChart);
        vo.setOrderTrend(buildRealOrderTrend());
        return vo;
    }

    private Map<String, Object> buildRealOrderTrend() {
        List<Map<String, Object>> rows = orderMapper.selectOrderCountByMonth();
        List<String> months = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = now.minusMonths(i);
            String monthStr = ym.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            months.add(ym.format(DateTimeFormatter.ofPattern("M月")));
            long count = rows.stream()
                    .filter(r -> monthStr.equals(r.get("monthKey")))
                    .mapToLong(r -> ((Number) r.get("orderCount")).longValue())
                    .findFirst().orElse(0);
            counts.add(count);
        }
        Map<String, Object> chart = new HashMap<>();
        chart.put("xData", months);
        chart.put("yData", counts);
        return chart;
    }

    private DashboardVO buildSimulatedData() {
        DashboardVO vo = new DashboardVO();
        vo.setAttractionCount(128);
        vo.setOrderCount(5234);
        vo.setUserCount(12456);
        vo.setTotalRevenue(new BigDecimal("1234567"));

        List<TopAttractionVO> simTop = new ArrayList<>();
        simTop.add(createTop("西湖", 9850, "0"));
        simTop.add(createTop("故宫", 8760, "525600"));
        simTop.add(createTop("长城", 7650, "306000"));
        simTop.add(createTop("九寨沟", 6540, "2027400"));
        simTop.add(createTop("黄山", 5430, "1031700"));
        vo.setTopAttractions(simTop);

        Map<String, Object> salesChart = new HashMap<>();
        salesChart.put("xData", Arrays.asList("西湖", "故宫", "长城", "九寨沟", "黄山", "张家界"));
        salesChart.put("yData", Arrays.asList(9850, 8760, 7650, 6540, 5430, 4320));
        vo.setSalesChart(salesChart);

        Map<String, Object> orderTrend = new HashMap<>();
        orderTrend.put("xData", Arrays.asList("1月", "2月", "3月", "4月", "5月", "6月"));
        orderTrend.put("yData", Arrays.asList(820, 932, 901, 934, 1290, 1330));
        vo.setOrderTrend(orderTrend);

        return vo;
    }

    @Data
    public static class DashboardVO {
        private Integer attractionCount;
        private Integer orderCount;
        private Integer userCount;
        private BigDecimal totalRevenue;
        private List<TopAttractionVO> topAttractions;
        private Map<String, Object> salesChart;
        private Map<String, Object> orderTrend;
    }

    private TopAttractionVO createTop(String name, int sales, String revenue) {
        TopAttractionVO t = new TopAttractionVO();
        t.setName(name);
        t.setSales(sales);
        t.setRevenue(new BigDecimal(revenue));
        return t;
    }

    @Data
    public static class TopAttractionVO {
        private String name;
        private Integer sales;
        private BigDecimal revenue;
    }
}
