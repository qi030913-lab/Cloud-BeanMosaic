package com.codex.pearlshop.shop.support;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopFormatSupportTest {

    @Test
    void generateOrderNoAddsRandomSuffixWithinSchemaLimit() {
        Set<String> orderNos = new HashSet<>();

        for (int index = 0; index < 200; index += 1) {
            String orderNo = ShopFormatSupport.generateOrderNo();
            assertEquals(21, orderNo.length());
            assertTrue(orderNo.matches("\\d{21}"));
            orderNos.add(orderNo);
        }

        assertEquals(200, orderNos.size());
    }
}
