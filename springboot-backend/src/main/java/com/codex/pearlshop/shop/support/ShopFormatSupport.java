package com.codex.pearlshop.shop.support;

import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Locale;
import java.util.UUID;

public final class ShopFormatSupport {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private ShopFormatSupport() {
    }

    public static String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    public static BigDecimal parsePrice(String price) {
        return new BigDecimal(price).setScale(2, RoundingMode.HALF_UP);
    }

    public static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String formatDate(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    public static String generateOrderNo() {
        String timestamp = ORDER_NO_FORMATTER.format(LocalDateTime.now());
        int randomSuffix = ThreadLocalRandom.current().nextInt(1000, 10_000);
        return timestamp + randomSuffix;
    }

    public static String generateProductCode(String categoryId) {
        return categoryId + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toLowerCase(Locale.ROOT);
    }

    public static String buildOrderDescription(String orderNo) {
        return "订单支付 " + orderNo;
    }

    public static String extractPrepayId(String packageValue) {
        if (!StringUtils.hasText(packageValue)) {
            return null;
        }
        return packageValue.startsWith("prepay_id=") ? packageValue.substring("prepay_id=".length()) : packageValue;
    }

    public static LocalDateTime parseSuccessTime(String successTime) {
        if (!StringUtils.hasText(successTime)) {
            return LocalDateTime.now();
        }
        return OffsetDateTime.parse(successTime).toLocalDateTime();
    }
}
