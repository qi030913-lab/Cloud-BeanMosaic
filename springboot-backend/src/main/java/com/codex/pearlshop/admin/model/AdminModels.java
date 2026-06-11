package com.codex.pearlshop.admin.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class AdminModels {

    private AdminModels() {
    }

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password
    ) {
    }

    public record LoginVO(
            String token,
            String username,
            List<String> roles
    ) {
    }

    public record SummaryCardVO(
            String title,
            String value,
            String change,
            String type
    ) {
    }

    public record NamedValueVO(
            String name,
            Integer value
    ) {
    }

    public record TodoItemVO(
            String label,
            Integer value
    ) {
    }

    public record DashboardOrderTrendVO(
            List<String> days,
            List<Integer> orderTrendData,
            List<Integer> paidOrderTrendData
    ) {
    }

    public record DashboardSalesTrendVO(
            List<String> days,
            List<Integer> salesTrendData
    ) {
    }

    public record OrderStatusTrendVO(
            List<String> days,
            List<Integer> pendingPay,
            List<Integer> pendingShip,
            List<Integer> pendingReceive,
            List<Integer> completed
    ) {
    }

    public record ProductPageItemVO(
            String id,
            String categoryId,
            String category,
            String name,
            String desc,
            String detailImageUrl,
            String detailContent,
            String price,
            Integer stock,
            Integer sales,
            String tag,
            Boolean onSale,
            String status
    ) {
    }

    public record CategoryVO(
            String id,
            String name,
            String desc
    ) {
    }

    public record ProductSaveRequest(
            String id,
            @NotBlank(message = "分类ID不能为空") String categoryId,
            String category,
            @NotBlank(message = "商品名称不能为空") String name,
            @NotBlank(message = "商品描述不能为空") String desc,
            String detailImageUrl,
            String detailContent,
            @NotBlank(message = "商品价格不能为空") String price,
            @NotNull(message = "库存不能为空")
            @Min(value = 0, message = "库存不能小于0") Integer stock,
            @NotNull(message = "销量不能为空")
            @Min(value = 0, message = "销量不能小于0") Integer sales,
            @NotBlank(message = "标签不能为空") String tag,
            @NotNull(message = "上下架状态不能为空") Boolean onSale
    ) {
    }

    public record ProductStatusUpdateRequest(
            @NotBlank(message = "商品ID不能为空") String id,
            @NotNull(message = "上下架状态不能为空") Boolean onSale
    ) {
    }

    public record ProductStockUpdateRequest(
            @NotBlank(message = "商品ID不能为空") String id,
            @NotNull(message = "库存不能为空")
            @Min(value = 0, message = "库存不能小于0") Integer stock
    ) {
    }

    public record OrderPageItemVO(
            String orderNo,
            String userName,
            String phone,
            String productSummary,
            String amount,
            String payStatus,
            String orderStatus,
            String createdAt,
            String address
    ) {
    }

    public record OrderDeliverRequest(
            @NotBlank(message = "订单号不能为空") String orderNo,
            String logisticsCompany,
            String logisticsNo
    ) {
    }

    public record UserPageItemVO(
            Long id,
            String nickname,
            String phone,
            Integer orderCount,
            String level,
            String city
    ) {
    }
}
