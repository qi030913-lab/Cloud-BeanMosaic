package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.persistence.mapper.DashboardMetricsMapper;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import com.codex.pearlshop.shop.support.ShopStatusSupport;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AdminDashboardService {

    private static final int TREND_DAYS = 14;
    private static final DateTimeFormatter DAY_LABEL_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    private final DashboardMetricsMapper dashboardMetricsMapper;

    public AdminDashboardService(DashboardMetricsMapper dashboardMetricsMapper) {
        this.dashboardMetricsMapper = dashboardMetricsMapper;
    }

    public List<AdminModels.SummaryCardVO> summary() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();
        LocalDateTime yesterdayStart = yesterday.atStartOfDay();

        BigDecimal todaySales = defaultAmount(dashboardMetricsMapper.sumPaidAmountBetween(todayStart, tomorrowStart));
        BigDecimal yesterdaySales = defaultAmount(dashboardMetricsMapper.sumPaidAmountBetween(yesterdayStart, todayStart));

        long todayOrders = dashboardMetricsMapper.countOrdersCreatedBetween(todayStart, tomorrowStart);
        long yesterdayOrders = dashboardMetricsMapper.countOrdersCreatedBetween(yesterdayStart, todayStart);

        long pendingShipOrders = dashboardMetricsMapper.countOrdersByStatus(ShopStatusSupport.ORDER_STATUS_PENDING_SHIP);
        long lowStockProducts = dashboardMetricsMapper.countLowStockProducts();

        return List.of(
                new AdminModels.SummaryCardVO("今日销售额", formatCurrency(todaySales), buildChangeRate(todaySales, yesterdaySales), "success"),
                new AdminModels.SummaryCardVO("今日订单数", String.valueOf(todayOrders), buildChangeRate(todayOrders, yesterdayOrders), "primary"),
                new AdminModels.SummaryCardVO("待发货订单", String.valueOf(pendingShipOrders), "实时", "warning"),
                new AdminModels.SummaryCardVO("库存预警商品", String.valueOf(lowStockProducts), "实时", "danger")
        );
    }

    public AdminModels.DashboardOrderTrendVO orderTrend() {
        TrendRange range = TrendRange.lastDays(TREND_DAYS);
        List<String> days = range.labels();

        Map<String, Integer> createdOrders = toIntegerSeries(range.keys(), dashboardMetricsMapper.countOrdersTrend(range.start(), range.end()));
        Map<String, Integer> paidOrders = toIntegerSeries(range.keys(), dashboardMetricsMapper.countPaidOrdersTrend(range.start(), range.end()));

        return new AdminModels.DashboardOrderTrendVO(
                days,
                range.keys().stream().map(day -> createdOrders.getOrDefault(day, 0)).toList(),
                range.keys().stream().map(day -> paidOrders.getOrDefault(day, 0)).toList()
        );
    }

    public AdminModels.DashboardSalesTrendVO salesTrend() {
        TrendRange range = TrendRange.lastDays(TREND_DAYS);
        List<String> days = range.labels();
        Map<String, Integer> paidAmount = toAmountSeries(range.keys(), dashboardMetricsMapper.sumPaidAmountTrend(range.start(), range.end()));

        return new AdminModels.DashboardSalesTrendVO(
                days,
                range.keys().stream().map(day -> paidAmount.getOrDefault(day, 0)).toList()
        );
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return dashboardMetricsMapper.countOrderSources().stream()
                .map(metric -> new AdminModels.NamedValueVO(sourceLabel(metric.getName()), metric.getValue().intValue()))
                .toList();
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return dashboardMetricsMapper.rankPaidOrderCategories().stream()
                .map(metric -> new AdminModels.NamedValueVO(metric.getName(), metric.getValue().intValue()))
                .toList();
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return dashboardMetricsMapper.findInventoryWarnings(5).stream()
                .map(metric -> new AdminModels.NamedValueVO(metric.getName(), metric.getValue().intValue()))
                .toList();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return List.of(
                new AdminModels.NamedValueVO("下单", Math.toIntExact(dashboardMetricsMapper.countAllOrders())),
                new AdminModels.NamedValueVO("支付成功", Math.toIntExact(dashboardMetricsMapper.countPaidOrders())),
                new AdminModels.NamedValueVO("已发货", Math.toIntExact(dashboardMetricsMapper.countDeliveredOrders())),
                new AdminModels.NamedValueVO("已签收", Math.toIntExact(dashboardMetricsMapper.countCompletedOrders()))
        );
    }

    public List<AdminModels.TodoItemVO> todoList() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();

        return List.of(
                new AdminModels.TodoItemVO("待支付超时订单", Math.toIntExact(dashboardMetricsMapper.countOverduePendingPayOrders(LocalDateTime.now().minusHours(2)))),
                new AdminModels.TodoItemVO("待发货订单", Math.toIntExact(dashboardMetricsMapper.countOrdersByStatus(ShopStatusSupport.ORDER_STATUS_PENDING_SHIP))),
                new AdminModels.TodoItemVO("库存低于 20 的商品", Math.toIntExact(dashboardMetricsMapper.countLowStockProducts())),
                new AdminModels.TodoItemVO("客服待跟进留言", Math.toIntExact(dashboardMetricsMapper.countOpenUnreadAdminConversations())),
                new AdminModels.TodoItemVO("今日新增用户", Math.toIntExact(dashboardMetricsMapper.countUsersCreatedBetween(todayStart, tomorrowStart)))
        );
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private String formatCurrency(BigDecimal amount) {
        String value = ShopFormatSupport.formatAmount(amount);
        return "¥ " + value;
    }

    private String buildChangeRate(BigDecimal current, BigDecimal previous) {
        BigDecimal currentValue = defaultAmount(current);
        BigDecimal previousValue = defaultAmount(previous);
        if (previousValue.compareTo(BigDecimal.ZERO) == 0) {
            return currentValue.compareTo(BigDecimal.ZERO) == 0 ? "0.0%" : "+100.0%";
        }

        BigDecimal ratio = currentValue.subtract(previousValue)
                .multiply(BigDecimal.valueOf(100L))
                .divide(previousValue, 1, RoundingMode.HALF_UP);
        return ratio.compareTo(BigDecimal.ZERO) >= 0 ? "+" + ratio.toPlainString() + "%" : ratio.toPlainString() + "%";
    }

    private String buildChangeRate(long current, long previous) {
        return buildChangeRate(BigDecimal.valueOf(current), BigDecimal.valueOf(previous));
    }

    private Map<String, Integer> toIntegerSeries(List<String> keys, List<DashboardMetricsMapper.DailyCountMetric> metrics) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String key : keys) {
            result.put(key, 0);
        }
        for (DashboardMetricsMapper.DailyCountMetric metric : metrics) {
            if (metric.getDay() != null) {
                result.put(metric.getDay(), metric.getValue() == null ? 0 : metric.getValue().intValue());
            }
        }
        return result;
    }

    private Map<String, Integer> toAmountSeries(List<String> keys, List<DashboardMetricsMapper.DailyAmountMetric> metrics) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String key : keys) {
            result.put(key, 0);
        }
        for (DashboardMetricsMapper.DailyAmountMetric metric : metrics) {
            if (metric.getDay() != null) {
                BigDecimal amount = defaultAmount(metric.getValue());
                result.put(metric.getDay(), amount.setScale(0, RoundingMode.HALF_UP).intValue());
            }
        }
        return result;
    }

    private String sourceLabel(String sourceType) {
        if (sourceType == null) {
            return "未知来源";
        }

        return switch (sourceType.toLowerCase(Locale.ROOT)) {
            case "home" -> "首页分类页";
            case "search" -> "搜索入口";
            case "repeat" -> "老客复购";
            case "campaign" -> "活动推荐";
            case "support" -> "客服补单";
            case "mini" -> "小程序";
            default -> sourceType;
        };
    }

    private record TrendRange(LocalDateTime start, LocalDateTime end, List<String> keys, List<String> labels) {
        private static TrendRange lastDays(int days) {
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.minusDays(days - 1L);
            List<String> keys = new ArrayList<>(days);
            List<String> labels = new ArrayList<>(days);
            for (int index = 0; index < days; index += 1) {
                LocalDate current = startDate.plusDays(index);
                keys.add(current.toString());
                labels.add(current.format(DAY_LABEL_FORMATTER));
            }
            return new TrendRange(startDate.atStartOfDay(), today.plusDays(1).atStartOfDay(), keys, labels);
        }
    }
}
