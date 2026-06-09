package com.codex.pearlshop.shop.support;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import org.springframework.util.StringUtils;

public final class ShopStatusSupport {

    public static final int ORDER_STATUS_PENDING_PAY = 0;
    public static final int ORDER_STATUS_PENDING_SHIP = 1;
    public static final int ORDER_STATUS_PENDING_RECEIVE = 2;
    public static final int ORDER_STATUS_COMPLETED = 3;
    public static final int ORDER_STATUS_CLOSED = 4;

    public static final int PAY_STATUS_UNPAID = 0;
    public static final int PAY_STATUS_PAID = 1;

    private static final int LOW_STOCK_THRESHOLD = 20;

    private ShopStatusSupport() {
    }

    public static String buildProductStatus(ProductEntity entity) {
        if (!Boolean.TRUE.equals(entity.getOnSale())) {
            return "已下架";
        }
        if (entity.getStock() != null && entity.getStock() <= LOW_STOCK_THRESHOLD) {
            return "库存预警";
        }
        return "上架中";
    }

    public static Integer orderStatusFromText(String text) {
        return switch (text) {
            case "待支付" -> ORDER_STATUS_PENDING_PAY;
            case "待发货" -> ORDER_STATUS_PENDING_SHIP;
            case "待收货" -> ORDER_STATUS_PENDING_RECEIVE;
            case "已完成" -> ORDER_STATUS_COMPLETED;
            case "已关闭" -> ORDER_STATUS_CLOSED;
            default -> throw new BusinessException("未知订单状态");
        };
    }

    public static Integer parseOrderStatus(String text) {
        if (!StringUtils.hasText(text) || "全部".equals(text)) {
            return null;
        }
        return orderStatusFromText(text);
    }

    public static Integer payStatusFromText(String text) {
        return switch (text) {
            case "已支付" -> PAY_STATUS_PAID;
            case "未支付" -> PAY_STATUS_UNPAID;
            default -> throw new BusinessException("未知支付状态");
        };
    }

    public static String orderStatusText(Integer status) {
        return switch (status) {
            case ORDER_STATUS_PENDING_PAY -> "待支付";
            case ORDER_STATUS_PENDING_SHIP -> "待发货";
            case ORDER_STATUS_PENDING_RECEIVE -> "待收货";
            case ORDER_STATUS_COMPLETED -> "已完成";
            case ORDER_STATUS_CLOSED -> "已关闭";
            default -> "未知状态";
        };
    }

    public static String payStatusText(Integer status) {
        return status != null && status == PAY_STATUS_PAID ? "已支付" : "未支付";
    }
}
