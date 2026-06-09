package com.codex.pearlshop.mini.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class MiniOrderModels {

    private MiniOrderModels() {
    }

    public record OrderItemVO(
            String productId,
            String name,
            String price,
            int quantity,
            String tag
    ) {
    }

    public record OrderVO(
            String id,
            String orderNo,
            String status,
            String payStatus,
            String amount,
            String createdAt,
            String receiver,
            String receiverPhone,
            String address,
            List<OrderItemVO> items
    ) {
    }

    public record OrderSubmitItem(
            @NotBlank(message = "商品ID不能为空") String productId,
            @NotNull(message = "数量不能为空")
            @Min(value = 1, message = "数量必须大于0") Integer quantity
    ) {
    }

    public record CreateOrderRequest(
            @Valid
            @NotEmpty(message = "订单商品不能为空") List<OrderSubmitItem> items,
            @Valid
            @NotNull(message = "收货地址不能为空") MiniAddressModels.AddressSaveRequest address,
            String remark
    ) {
    }

    public record OrderStatusUpdateRequest(
            String orderNo,
            String orderId,
            @NotBlank(message = "订单状态不能为空") String status
    ) {
        @AssertTrue(message = "订单号不能为空")
        public boolean hasOrderNo() {
            return resolvedOrderNo() != null && !resolvedOrderNo().isBlank();
        }

        public String resolvedOrderNo() {
            if (orderNo != null && !orderNo.isBlank()) {
                return orderNo;
            }
            return orderId;
        }
    }
}
