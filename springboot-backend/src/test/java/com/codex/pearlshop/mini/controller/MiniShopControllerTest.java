package com.codex.pearlshop.mini.controller;

import com.codex.pearlshop.common.exception.BusinessException;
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

@ExtendWith(MockitoExtension.class)
class MiniShopControllerTest {

    @Mock
    private MiniShopService miniShopService;

    @InjectMocks
    private MiniShopController miniShopController;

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
