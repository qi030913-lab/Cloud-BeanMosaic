package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.config.WechatMiniProperties;
import com.codex.pearlshop.config.WechatPayProperties;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.http.HttpHeaders;
import com.wechat.pay.java.core.http.HttpMethod;
import com.wechat.pay.java.core.http.HttpRequest;
import com.wechat.pay.java.core.http.JsonRequestBody;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WechatPayGatewayServiceTest {

    @Mock
    private ObjectProvider<JsapiServiceExtension> jsapiServiceExtensionProvider;

    @Mock
    private ObjectProvider<NotificationConfig> notificationConfigProvider;

    @Mock
    private JsapiServiceExtension jsapiServiceExtension;

    private WechatPayProperties wechatPayProperties;
    private WechatMiniProperties wechatMiniProperties;
    private WechatPayGatewayService wechatPayGatewayService;

    @BeforeEach
    void setUp() {
        wechatPayProperties = new WechatPayProperties();
        wechatPayProperties.setEnabled(true);
        wechatPayProperties.setMerchantId("1900000109");
        wechatPayProperties.setNotifyUrl("https://example.com/pay/notify");

        wechatMiniProperties = new WechatMiniProperties();
        wechatMiniProperties.setAppId("wx-test-app");

        wechatPayGatewayService = new WechatPayGatewayService(
                wechatPayProperties,
                wechatMiniProperties,
                jsapiServiceExtensionProvider,
                notificationConfigProvider
        );
    }

    @Test
    void prepayReturnsPreparedPaymentInfoWhenGatewaySucceeds() {
        OrderEntity order = buildOrder();
        PrepayWithRequestPaymentResponse response = new PrepayWithRequestPaymentResponse();
        response.setAppId("wx-test-app");
        response.setTimeStamp("1717910400");
        response.setNonceStr("nonce-1");
        response.setPackageVal("prepay_id=mock");
        response.setSignType("RSA");
        response.setPaySign("sign-1");

        when(jsapiServiceExtensionProvider.getIfAvailable()).thenReturn(jsapiServiceExtension);
        when(jsapiServiceExtension.prepayWithRequestPayment(any())).thenReturn(response);

        MiniPaymentModels.PayPrepareVO payPrepareVO = wechatPayGatewayService.prepay(order, "openid-1", "订单支付");

        assertEquals("ORDER-3001", payPrepareVO.orderNo());
        assertEquals("ORDER-3001", payPrepareVO.orderId());
        assertEquals("58.00", payPrepareVO.payAmount());
        assertEquals("wx-test-app", payPrepareVO.appId());
        assertEquals("待支付", payPrepareVO.status());
    }

    @Test
    void prepayFailsFastWhenPayConfigurationIsIncomplete() {
        wechatPayProperties.setNotifyUrl(null);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> wechatPayGatewayService.prepay(buildOrder(), "openid-1", "订单支付")
        );

        assertEquals(500, exception.getCode());
    }

    @Test
    void closeOrderIgnoresAlreadyClosedAndMissingOrderErrors() {
        when(jsapiServiceExtensionProvider.getIfAvailable()).thenReturn(jsapiServiceExtension);

        ServiceException ignored = new ServiceException(
                buildHttpRequest(),
                400,
                "{\"code\":\"ORDER_CLOSED\",\"message\":\"already closed\"}"
        );
        doThrow(ignored).when(jsapiServiceExtension).closeOrder(any());

        wechatPayGatewayService.closeOrder("ORDER-3001");
    }

    @Test
    void closeOrderThrowsWhenGatewayReturnsUnexpectedBusinessError() {
        when(jsapiServiceExtensionProvider.getIfAvailable()).thenReturn(jsapiServiceExtension);

        ServiceException fatal = new ServiceException(
                buildHttpRequest(),
                400,
                "{\"code\":\"SYSTEM_ERROR\",\"message\":\"gateway broken\"}"
        );
        doThrow(fatal).when(jsapiServiceExtension).closeOrder(any());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> wechatPayGatewayService.closeOrder("ORDER-3001")
        );

        assertEquals(500, exception.getCode());
    }

    @Test
    void closeOrderReturnsSilentlyWhenPayFeatureIsDisabled() {
        wechatPayProperties.setEnabled(false);

        wechatPayGatewayService.closeOrder("ORDER-3001");
    }

    private OrderEntity buildOrder() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("ORDER-3001");
        order.setPayAmount(new BigDecimal("58.00"));
        order.setCreatedAt(LocalDateTime.of(2026, 6, 9, 12, 30));
        return order;
    }

    private HttpRequest buildHttpRequest() {
        try {
            return new HttpRequest.Builder()
                    .httpMethod(HttpMethod.POST)
                    .url(new URL("https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi"))
                    .headers(new HttpHeaders())
                    .body(new JsonRequestBody.Builder().body("{}").build())
                    .build();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
