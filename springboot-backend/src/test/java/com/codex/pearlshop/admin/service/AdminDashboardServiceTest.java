package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.persistence.mapper.DashboardMetricsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private DashboardMetricsMapper dashboardMetricsMapper;

    @Test
    void summaryUsesLiveMetricsInsteadOfStaticValues() {
        AdminDashboardService service = new AdminDashboardService(dashboardMetricsMapper);

        when(dashboardMetricsMapper.sumPaidAmountBetween(any(), any()))
                .thenReturn(new BigDecimal("128.50"), new BigDecimal("100.00"));
        when(dashboardMetricsMapper.countOrdersCreatedBetween(any(), any()))
                .thenReturn(8L, 4L);
        when(dashboardMetricsMapper.countOrdersByStatus(anyInt())).thenReturn(3L);
        when(dashboardMetricsMapper.countLowStockProducts()).thenReturn(2L);

        List<AdminModels.SummaryCardVO> cards = service.summary();

        assertEquals("¥ 128.50", cards.get(0).value());
        assertEquals("+28.5%", cards.get(0).change());
        assertEquals("8", cards.get(1).value());
        assertEquals("+100.0%", cards.get(1).change());
        assertEquals("3", cards.get(2).value());
        assertEquals("实时", cards.get(2).change());
        assertEquals("2", cards.get(3).value());
    }

    @Test
    void dashboardSeriesAndListsMapAggregatedMetrics() {
        AdminDashboardService service = new AdminDashboardService(dashboardMetricsMapper);

        DashboardMetricsMapper.DailyCountMetric orderDay = new DashboardMetricsMapper.DailyCountMetric();
        orderDay.setDay("2026-06-10");
        orderDay.setValue(5L);

        DashboardMetricsMapper.DailyCountMetric paidDay = new DashboardMetricsMapper.DailyCountMetric();
        paidDay.setDay("2026-06-10");
        paidDay.setValue(3L);

        DashboardMetricsMapper.DailyAmountMetric salesDay = new DashboardMetricsMapper.DailyAmountMetric();
        salesDay.setDay("2026-06-10");
        salesDay.setValue(new BigDecimal("88.60"));

        DashboardMetricsMapper.NamedMetric source = new DashboardMetricsMapper.NamedMetric();
        source.setName("search");
        source.setValue(7L);

        DashboardMetricsMapper.NamedMetric category = new DashboardMetricsMapper.NamedMetric();
        category.setName("工具");
        category.setValue(9L);

        DashboardMetricsMapper.NamedMetric inventory = new DashboardMetricsMapper.NamedMetric();
        inventory.setName("精密镊子");
        inventory.setValue(6L);

        when(dashboardMetricsMapper.countOrdersTrend(any(), any())).thenReturn(List.of(orderDay));
        when(dashboardMetricsMapper.countPaidOrdersTrend(any(), any())).thenReturn(List.of(paidDay));
        when(dashboardMetricsMapper.sumPaidAmountTrend(any(), any())).thenReturn(List.of(salesDay));
        when(dashboardMetricsMapper.countOrderSources()).thenReturn(List.of(source));
        when(dashboardMetricsMapper.rankPaidOrderCategories()).thenReturn(List.of(category));
        when(dashboardMetricsMapper.findInventoryWarnings(anyInt())).thenReturn(List.of(inventory));
        when(dashboardMetricsMapper.countAllOrders()).thenReturn(12L);
        when(dashboardMetricsMapper.countPaidOrders()).thenReturn(9L);
        when(dashboardMetricsMapper.countDeliveredOrders()).thenReturn(6L);
        when(dashboardMetricsMapper.countCompletedOrders()).thenReturn(4L);
        when(dashboardMetricsMapper.countOverduePendingPayOrders(any())).thenReturn(2L);
        when(dashboardMetricsMapper.countOrdersByStatus(anyInt())).thenReturn(3L);
        when(dashboardMetricsMapper.countLowStockProducts()).thenReturn(1L);
        when(dashboardMetricsMapper.countOpenUnreadAdminConversations()).thenReturn(5L);
        when(dashboardMetricsMapper.countUsersCreatedBetween(any(), any())).thenReturn(4L);

        AdminModels.DashboardOrderTrendVO orderTrend = service.orderTrend();
        AdminModels.DashboardSalesTrendVO salesTrend = service.salesTrend();
        List<AdminModels.NamedValueVO> sourceDistribution = service.sourceDistribution();
        List<AdminModels.NamedValueVO> categoryRanking = service.categoryRanking();
        List<AdminModels.NamedValueVO> inventoryWarning = service.inventoryWarning();
        List<AdminModels.NamedValueVO> fulfillmentFunnel = service.fulfillmentFunnel();
        List<AdminModels.TodoItemVO> todoList = service.todoList();

        assertEquals(14, orderTrend.days().size());
        assertEquals(5, orderTrend.orderTrendData().stream().mapToInt(Integer::intValue).sum());
        assertEquals(3, orderTrend.paidOrderTrendData().stream().mapToInt(Integer::intValue).sum());
        assertEquals(89, salesTrend.salesTrendData().stream().mapToInt(Integer::intValue).sum());
        assertEquals("搜索入口", sourceDistribution.get(0).name());
        assertEquals(7, sourceDistribution.get(0).value());
        assertEquals("工具", categoryRanking.get(0).name());
        assertEquals("精密镊子", inventoryWarning.get(0).name());
        assertEquals(12, fulfillmentFunnel.get(0).value());
        assertEquals(2, todoList.get(0).value());
        assertEquals(5, todoList.get(3).value());
        assertEquals(4, todoList.get(4).value());
    }
}
