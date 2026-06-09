package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniSessionUser;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import com.codex.pearlshop.persistence.mapper.PayTransactionMapper;
import com.codex.pearlshop.shop.support.MiniSessionSupport;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class MiniPaymentService {

    private final PayTransactionMapper payTransactionMapper;
    private final MiniSessionSupport miniSessionSupport;
    private final MiniOrderService miniOrderService;
    private final WechatPayGatewayService wechatPayGatewayService;
    private final PaymentLifecycleService paymentLifecycleService;

    public MiniPaymentService(PayTransactionMapper payTransactionMapper,
                              MiniSessionSupport miniSessionSupport,
                              MiniOrderService miniOrderService,
                              WechatPayGatewayService wechatPayGatewayService,
                              PaymentLifecycleService paymentLifecycleService) {
        this.payTransactionMapper = payTransactionMapper;
        this.miniSessionSupport = miniSessionSupport;
        this.miniOrderService = miniOrderService;
        this.wechatPayGatewayService = wechatPayGatewayService;
        this.paymentLifecycleService = paymentLifecycleService;
    }

    @Transactional
    public MiniPaymentModels.PayPrepareVO unifiedOrder(String orderNo) {
        OrderEntity order = miniOrderService.requireOwnedOrder(orderNo);
        if (order.getOrderStatus() != paymentLifecycleService.pendingPayStatus()
                || order.getPayStatus() != paymentLifecycleService.unpaidStatus()) {
            throw new BusinessException("当前订单不能发起支付");
        }

        MiniSessionUser currentUser = miniSessionSupport.requireCurrentUser();
        MiniPaymentModels.PayPrepareVO payPrepareVO = wechatPayGatewayService.prepay(
                order,
                currentUser.openId(),
                ShopFormatSupport.buildOrderDescription(order.getOrderNo())
        );

        PayTransactionEntity transaction = payTransactionMapper.findByOrderNo(orderNo);
        if (transaction == null) {
            transaction = new PayTransactionEntity();
            transaction.setOrderNo(orderNo);
            transaction.setOpenid(currentUser.openId());
            transaction.setPrepayId(ShopFormatSupport.extractPrepayId(payPrepareVO.packageValue()));
            transaction.setTransactionNo(null);
            transaction.setPayAmount(order.getPayAmount());
            transaction.setPayStatus(paymentLifecycleService.unpaidStatus());
            transaction.setTradeState("NOTPAY");
            transaction.setSuccessTime(null);
            transaction.setNotifyTime(null);
            transaction.setNotifyRaw(null);
            payTransactionMapper.insert(transaction);
        } else {
            transaction.setOpenid(currentUser.openId());
            transaction.setPrepayId(ShopFormatSupport.extractPrepayId(payPrepareVO.packageValue()));
            transaction.setPayAmount(order.getPayAmount());
            transaction.setPayStatus(paymentLifecycleService.unpaidStatus());
            transaction.setTradeState("NOTPAY");
            payTransactionMapper.update(transaction);
        }

        return payPrepareVO;
    }

    @Transactional
    public void handlePaymentNotify(MiniPaymentModels.PaymentNotifyHeaders headers, String body) {
        Transaction transaction = wechatPayGatewayService.parseTransaction(headers, body);
        if (transaction.getTradeState() != Transaction.TradeStateEnum.SUCCESS) {
            return;
        }

        String orderNo = transaction.getOutTradeNo();
        OrderEntity order = paymentLifecycleService.requireOrder(orderNo);

        Integer totalFen = transaction.getAmount() == null ? null : transaction.getAmount().getTotal();
        if (totalFen == null || totalFen != order.getPayAmount().multiply(BigDecimal.valueOf(100L)).intValue()) {
            throw new BusinessException(400, "支付金额校验失败");
        }

        String openId = transaction.getPayer() == null ? null : transaction.getPayer().getOpenid();
        if (!StringUtils.hasText(openId)) {
            throw new BusinessException(400, "支付用户信息缺失");
        }

        PayTransactionEntity payment = payTransactionMapper.findByOrderNo(orderNo);
        if (payment != null && payment.getPayStatus() != null && payment.getPayStatus() == paymentLifecycleService.paidStatus()) {
            return;
        }

        paymentLifecycleService.markOrderPaid(
                order,
                payment,
                openId,
                transaction.getTransactionId(),
                "SUCCESS",
                ShopFormatSupport.parseSuccessTime(transaction.getSuccessTime()),
                body
        );
    }
}
