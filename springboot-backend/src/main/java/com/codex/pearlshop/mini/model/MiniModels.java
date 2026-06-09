package com.codex.pearlshop.mini.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class MiniModels {

    private MiniModels() {
    }

    public record CategoryVO(
            String id,
            String name,
            String desc
    ) {
    }

    public record ProductVO(
            String id,
            String categoryId,
            String categoryName,
            String name,
            String desc,
            String price,
            int stock,
            int sales,
            String tag,
            String status
    ) {
    }

    public record CartItemVO(
            String id,
            String categoryId,
            String categoryName,
            String name,
            String desc,
            String price,
            int stock,
            int sales,
            String tag,
            int quantity
    ) {
    }

    public record CartSummaryVO(
            int count,
            String amount
    ) {
    }

    public record CartListVO(
            List<CartItemVO> items,
            CartSummaryVO summary
    ) {
    }

    public record AddressVO(
            Long id,
            String receiverName,
            String receiverPhone,
            String province,
            String city,
            String district,
            String detailAddress,
            Boolean isDefault
    ) {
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

    public record LoginRequest(
            @NotBlank(message = "code不能为空") String code
    ) {
    }

    public record LoginVO(
            Long userId,
            String openId,
            String token,
            String nickname
    ) {
    }

    public record CartAddRequest(
            @NotBlank(message = "商品ID不能为空") String productId,
            @NotNull(message = "数量不能为空")
            @Min(value = 1, message = "数量必须大于0") Integer quantity
    ) {
    }

    public record CartUpdateRequest(
            @NotBlank(message = "商品ID不能为空") String productId,
            @NotNull(message = "数量不能为空")
            @Min(value = 0, message = "数量不能小于0") Integer quantity
    ) {
    }

    public record AddressSaveRequest(
            @NotBlank(message = "收件人不能为空") String receiverName,
            @NotBlank(message = "手机号不能为空") String receiverPhone,
            @NotBlank(message = "省份不能为空") String province,
            @NotBlank(message = "城市不能为空") String city,
            @NotBlank(message = "区县不能为空") String district,
            @NotBlank(message = "详细地址不能为空") String detailAddress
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
            @NotNull(message = "收货地址不能为空") AddressSaveRequest address,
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

    public record PayUnifiedOrderRequest(
            String orderNo,
            String orderId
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

    public record PaymentNotifyHeaders(
            String serial,
            String nonce,
            String signature,
            String timestamp,
            String signType
    ) {
    }

    public record PayPrepareVO(
            String orderId,
            String orderNo,
            String payAmount,
            String appId,
            String timeStamp,
            String nonceStr,
            String packageValue,
            String signType,
            String paySign,
            String status
    ) {
    }
}
