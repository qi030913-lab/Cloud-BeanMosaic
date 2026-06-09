package com.codex.pearlshop.mini.model;

import jakarta.validation.constraints.AssertTrue;

public final class MiniPaymentModels {

    private MiniPaymentModels() {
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
