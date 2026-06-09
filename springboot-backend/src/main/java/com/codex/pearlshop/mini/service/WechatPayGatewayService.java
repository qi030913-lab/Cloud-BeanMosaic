package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.config.WechatMiniProperties;
import com.codex.pearlshop.config.WechatPayProperties;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.wechat.pay.java.core.exception.HttpException;
import com.wechat.pay.java.core.exception.MalformedMessageException;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.exception.ValidationException;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.CloseOrderRequest;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
public class WechatPayGatewayService {

    private final WechatPayProperties wechatPayProperties;
    private final WechatMiniProperties wechatMiniProperties;
    private final ObjectProvider<JsapiServiceExtension> jsapiServiceExtensionProvider;
    private final ObjectProvider<NotificationConfig> notificationConfigProvider;

    public WechatPayGatewayService(WechatPayProperties wechatPayProperties,
                                   WechatMiniProperties wechatMiniProperties,
                                   ObjectProvider<JsapiServiceExtension> jsapiServiceExtensionProvider,
                                   ObjectProvider<NotificationConfig> notificationConfigProvider) {
        this.wechatPayProperties = wechatPayProperties;
        this.wechatMiniProperties = wechatMiniProperties;
        this.jsapiServiceExtensionProvider = jsapiServiceExtensionProvider;
        this.notificationConfigProvider = notificationConfigProvider;
    }

    public boolean isEnabled() {
        return wechatPayProperties.isEnabled();
    }

    public MiniPaymentModels.PayPrepareVO prepay(OrderEntity order, String openId, String description) {
        ensurePayConfigured();
        JsapiServiceExtension service = jsapiServiceExtensionProvider.getIfAvailable();
        if (service == null) {
            throw new BusinessException(500, "微信支付服务未初始化");
        }

        PrepayRequest request = new PrepayRequest();
        request.setAppid(wechatMiniProperties.getAppId());
        request.setMchid(wechatPayProperties.getMerchantId());
        request.setDescription(description);
        request.setOutTradeNo(order.getOrderNo());
        request.setNotifyUrl(wechatPayProperties.getNotifyUrl());
        request.setTimeExpire(order.getCreatedAt().plusHours(2).atOffset(ZoneOffset.ofHours(8))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));

        Amount amount = new Amount();
        amount.setTotal(toFen(order.getPayAmount()));
        amount.setCurrency("CNY");
        request.setAmount(amount);

        Payer payer = new Payer();
        payer.setOpenid(openId);
        request.setPayer(payer);

        try {
            PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);
            return new MiniPaymentModels.PayPrepareVO(
                    order.getOrderNo(),
                    order.getOrderNo(),
                    order.getPayAmount().setScale(2).toPlainString(),
                    response.getAppId(),
                    response.getTimeStamp(),
                    response.getNonceStr(),
                    response.getPackageVal(),
                    response.getSignType(),
                    response.getPaySign(),
                    "待支付"
            );
        } catch (ServiceException exception) {
            throw new BusinessException(500, "微信支付下单失败: " + exception.getErrorMessage());
        } catch (HttpException | ValidationException | MalformedMessageException exception) {
            throw new BusinessException(500, "微信支付下单失败");
        }
    }

    public void closeOrder(String orderNo) {
        if (!isEnabled()) {
            return;
        }
        JsapiServiceExtension service = jsapiServiceExtensionProvider.getIfAvailable();
        if (service == null) {
            return;
        }

        CloseOrderRequest request = new CloseOrderRequest();
        request.setMchid(wechatPayProperties.getMerchantId());
        request.setOutTradeNo(orderNo);
        try {
            service.closeOrder(request);
        } catch (ServiceException exception) {
            if (!"ORDER_NOT_EXISTS".equals(exception.getErrorCode()) && !"ORDER_CLOSED".equals(exception.getErrorCode())) {
                throw new BusinessException(500, "关闭微信支付订单失败: " + exception.getErrorMessage());
            }
        } catch (HttpException | ValidationException | MalformedMessageException exception) {
            throw new BusinessException(500, "关闭微信支付订单失败");
        }
    }

    public Transaction parseTransaction(MiniPaymentModels.PaymentNotifyHeaders headers, String body) {
        ensurePayConfigured();
        NotificationConfig notificationConfig = notificationConfigProvider.getIfAvailable();
        if (notificationConfig == null) {
            throw new BusinessException(500, "微信支付回调验签器未初始化");
        }

        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(headers.serial())
                .nonce(headers.nonce())
                .signature(headers.signature())
                .timestamp(headers.timestamp())
                .signType(headers.signType())
                .body(body)
                .build();

        try {
            NotificationParser parser = new NotificationParser(notificationConfig);
            return parser.parse(requestParam, Transaction.class);
        } catch (ValidationException exception) {
            throw new BusinessException(401, "微信支付回调验签失败");
        } catch (MalformedMessageException exception) {
            throw new BusinessException(400, "微信支付回调报文无效");
        }
    }

    private void ensurePayConfigured() {
        if (!isEnabled()) {
            throw new BusinessException(500, "请先配置微信支付商户参数");
        }
        if (!StringUtils.hasText(wechatMiniProperties.getAppId())
                || !StringUtils.hasText(wechatPayProperties.getMerchantId())
                || !StringUtils.hasText(wechatPayProperties.getNotifyUrl())) {
            throw new BusinessException(500, "微信支付配置不完整");
        }
    }

    private int toFen(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100L)).intValueExact();
    }
}
