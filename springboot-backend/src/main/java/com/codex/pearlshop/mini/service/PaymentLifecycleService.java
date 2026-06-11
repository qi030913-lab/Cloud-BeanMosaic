package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.OrderItemEntity;
import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import com.codex.pearlshop.persistence.mapper.OrderItemMapper;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.persistence.mapper.PayTransactionMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.codex.pearlshop.shop.support.ShopStatusSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentLifecycleService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final PayTransactionMapper payTransactionMapper;
    private final ShopEntitySupport shopEntitySupport;

    public PaymentLifecycleService(OrderMapper orderMapper,
                                   OrderItemMapper orderItemMapper,
                                   ProductMapper productMapper,
                                   UserMapper userMapper,
                                   PayTransactionMapper payTransactionMapper,
                                   ShopEntitySupport shopEntitySupport) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.payTransactionMapper = payTransactionMapper;
        this.shopEntitySupport = shopEntitySupport;
    }

    public int pendingPayStatus() {
        return ShopStatusSupport.ORDER_STATUS_PENDING_PAY;
    }

    public int unpaidStatus() {
        return ShopStatusSupport.PAY_STATUS_UNPAID;
    }

    public int paidStatus() {
        return ShopStatusSupport.PAY_STATUS_PAID;
    }

    public OrderEntity requireOrder(String orderNo) {
        return shopEntitySupport.requireOrder(orderNo);
    }

    @Transactional
    public void markOrderPaid(OrderEntity order,
                              PayTransactionEntity transaction,
                              String openId,
                              String transactionId,
                              String tradeState,
                              LocalDateTime successTime,
                              String notifyRaw) {
        if (order.getPayStatus() != null && order.getPayStatus() == ShopStatusSupport.PAY_STATUS_PAID) {
            return;
        }
        if (order.getOrderStatus() != ShopStatusSupport.ORDER_STATUS_PENDING_PAY) {
            throw new BusinessException("当前订单状态不允许支付成功");
        }

        LocalDateTime resolvedPayTime = successTime == null ? LocalDateTime.now() : successTime;
        int updated = orderMapper.updatePaymentStatusIfMatch(
                order.getOrderNo(),
                ShopStatusSupport.ORDER_STATUS_PENDING_PAY,
                ShopStatusSupport.PAY_STATUS_UNPAID,
                ShopStatusSupport.ORDER_STATUS_PENDING_SHIP,
                ShopStatusSupport.PAY_STATUS_PAID,
                resolvedPayTime
        );
        if (updated == 0) {
            OrderEntity latestOrder = requireOrder(order.getOrderNo());
            if (latestOrder.getPayStatus() != null && latestOrder.getPayStatus() == ShopStatusSupport.PAY_STATUS_PAID) {
                return;
            }
            throw new BusinessException("当前订单状态不允许支付成功");
        }

        List<OrderItemEntity> items = orderItemMapper.findByOrderNo(order.getOrderNo());
        for (OrderItemEntity item : items) {
            int affected = productMapper.decreaseStock(item.getProductCode(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException(item.getProductName() + " 支付时库存不足");
            }
        }

        order.setOrderStatus(ShopStatusSupport.ORDER_STATUS_PENDING_SHIP);
        order.setPayStatus(ShopStatusSupport.PAY_STATUS_PAID);
        order.setPayTime(resolvedPayTime);
        userMapper.increaseOrderCount(order.getUserId());

        PayTransactionEntity entity = transaction == null ? new PayTransactionEntity() : transaction;
        if (transaction == null) {
            entity.setOrderNo(order.getOrderNo());
        }
        entity.setOpenid(openId);
        entity.setPrepayId(entity.getPrepayId());
        entity.setTransactionNo(transactionId);
        entity.setPayAmount(order.getPayAmount());
        entity.setPayStatus(ShopStatusSupport.PAY_STATUS_PAID);
        entity.setTradeState(tradeState);
        entity.setSuccessTime(order.getPayTime());
        entity.setNotifyTime(LocalDateTime.now());
        entity.setNotifyRaw(notifyRaw);

        if (transaction == null) {
            payTransactionMapper.insert(entity);
        } else {
            payTransactionMapper.update(entity);
        }
    }
}
