package com.codex.pearlshop.mini.controller;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniCatalogModels;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import com.codex.pearlshop.mini.service.MiniShopService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MiniShopControllerTest {

    @Mock
    private MiniShopService miniShopService;

    @InjectMocks
    private MiniShopController miniShopController;

    @Test
    void getProductDetailDelegatesToService() {
        MiniCatalogModels.ProductDetailVO detailVO = new MiniCatalogModels.ProductDetailVO(
                "must-1",
                "must",
                "必选商品",
                "B色系补装（32包）",
                "基础配色覆盖高，适合补库存",
                "https://example.com/detail.jpg",
                "详情说明",
                "32.00",
                128,
                316,
                "热销组合",
                "上架中"
        );
        when(miniShopService.getProductDetail("must-1")).thenReturn(detailVO);

        assertEquals(detailVO, miniShopController.getProductDetail("must-1").data());
    }

    @Test
    void payNotifyReturnsNoContentWhenHandledSuccessfully() {
        doNothing().when(miniShopService).handlePaymentNotify(
                new MiniPaymentModels.PaymentNotifyHeaders("serial", "nonce", "signature", "timestamp", "RSA"),
                "{\"event\":\"ok\"}"
        );

        ResponseEntity<?> response = miniShopController.payNotify(
                "serial",
                "nonce",
                "signature",
                "timestamp",
                "RSA",
                "{\"event\":\"ok\"}"
        );

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void payNotifyReturnsBadRequestForBusinessValidationFailure() {
        doThrow(new BusinessException(400, "invalid notify"))
                .when(miniShopService)
                .handlePaymentNotify(new MiniPaymentModels.PaymentNotifyHeaders("serial", "nonce", "signature", "timestamp", "RSA"),
                        "{\"event\":\"bad\"}");

        ResponseEntity<?> response = miniShopController.payNotify(
                "serial",
                "nonce",
                "signature",
                "timestamp",
                "RSA",
                "{\"event\":\"bad\"}"
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(String.valueOf(response.getBody()).contains("FAIL"));
        assertTrue(String.valueOf(response.getBody()).contains("invalid notify"));
    }

    @Test
    void payNotifyReturnsServerErrorForUnexpectedException() {
        doThrow(new IllegalStateException("boom"))
                .when(miniShopService)
                .handlePaymentNotify(new MiniPaymentModels.PaymentNotifyHeaders("serial", "nonce", "signature", "timestamp", "RSA"),
                        "{\"event\":\"boom\"}");

        ResponseEntity<?> response = miniShopController.payNotify(
                "serial",
                "nonce",
                "signature",
                "timestamp",
                "RSA",
                "{\"event\":\"boom\"}"
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(String.valueOf(response.getBody()).contains("FAIL"));
    }
}
