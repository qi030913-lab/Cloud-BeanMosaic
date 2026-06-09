package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.shop.support.ShopAssembler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminDashboardService {

    private final ProductMapper productMapper;
    private final ShopAssembler shopAssembler;

    public AdminDashboardService(ProductMapper productMapper, ShopAssembler shopAssembler) {
        this.productMapper = productMapper;
        this.shopAssembler = shopAssembler;
    }

    public List<AdminModels.SummaryCardVO> summary() {
        return List.of(
                new AdminModels.SummaryCardVO("今日销售额", "¥ 18,628", "+12.8%", "success"),
                new AdminModels.SummaryCardVO("今日订单数", "286", "+8.3%", "primary"),
                new AdminModels.SummaryCardVO("待发货订单", "46", "-3.1%", "warning"),
                new AdminModels.SummaryCardVO("库存预警商品", "9", "+2", "danger")
        );
    }

    public AdminModels.DashboardOrderTrendVO orderTrend() {
        return new AdminModels.DashboardOrderTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(122, 138, 126, 165, 182, 201, 188, 223, 236, 228, 244, 252, 268, 286),
                List.of(96, 118, 104, 138, 156, 173, 168, 187, 195, 201, 214, 226, 241, 259)
        );
    }

    public AdminModels.DashboardSalesTrendVO salesTrend() {
        return new AdminModels.DashboardSalesTrendVO(
                List.of("05-24", "05-25", "05-26", "05-27", "05-28", "05-29", "05-30", "05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(6200, 7150, 6890, 8220, 9060, 10150, 9800, 11360, 11980, 12420, 13240, 14680, 15990, 18628)
        );
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return List.of(
                new AdminModels.NamedValueVO("首页分类页", 46),
                new AdminModels.NamedValueVO("搜索入口", 22),
                new AdminModels.NamedValueVO("老客复购", 18),
                new AdminModels.NamedValueVO("活动推荐", 9),
                new AdminModels.NamedValueVO("客服补单", 5)
        );
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return List.of(
                new AdminModels.NamedValueVO("9大色系补装", 662),
                new AdminModels.NamedValueVO("必选商品", 538),
                new AdminModels.NamedValueVO("纯豆+色号贴", 412),
                new AdminModels.NamedValueVO("点豆工具", 321),
                new AdminModels.NamedValueVO("黑白透肤补装", 188)
        );
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return productMapper.findAdminList(null, null, "库存预警", 0, 5).stream()
                .map(item -> new AdminModels.NamedValueVO(item.getName(), item.getStock()))
                .toList();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return List.of(
                new AdminModels.NamedValueVO("下单", 286),
                new AdminModels.NamedValueVO("支付成功", 259),
                new AdminModels.NamedValueVO("已发货", 214),
                new AdminModels.NamedValueVO("已签收", 196)
        );
    }

    public List<AdminModels.TodoItemVO> todoList() {
        return List.of(
                new AdminModels.TodoItemVO("待支付超时订单", 14),
                new AdminModels.TodoItemVO("待发货订单", 46),
                new AdminModels.TodoItemVO("库存低于 20 的商品", 9),
                new AdminModels.TodoItemVO("客服待跟进留言", 6),
                new AdminModels.TodoItemVO("今日新增用户", 39)
        );
    }
}
