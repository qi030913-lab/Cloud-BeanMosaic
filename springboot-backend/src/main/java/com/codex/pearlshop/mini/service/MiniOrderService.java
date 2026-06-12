package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniAddressModels;
import com.codex.pearlshop.mini.model.MiniOrderModels;
import com.codex.pearlshop.persistence.entity.AddressEntity;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.OrderItemEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.CartMapper;
import com.codex.pearlshop.persistence.mapper.OrderItemMapper;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.shop.support.MiniSessionSupport;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import com.codex.pearlshop.shop.support.ShopStatusSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MiniOrderService {

    private static final Logger log = LoggerFactory.getLogger(MiniOrderService.class);

    private final CartMapper cartMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final MiniSessionSupport miniSessionSupport;
    private final ShopEntitySupport shopEntitySupport;
    private final ShopAssembler shopAssembler;
    private final WechatPayGatewayService wechatPayGatewayService;

    public MiniOrderService(CartMapper cartMapper,
                            OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            ProductMapper productMapper,
                            MiniSessionSupport miniSessionSupport,
                            ShopEntitySupport shopEntitySupport,
                            ShopAssembler shopAssembler,
                            WechatPayGatewayService wechatPayGatewayService) {
        this.cartMapper = cartMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.miniSessionSupport = miniSessionSupport;
        this.shopEntitySupport = shopEntitySupport;
        this.shopAssembler = shopAssembler;
        this.wechatPayGatewayService = wechatPayGatewayService;
    }

    public List<MiniOrderModels.OrderVO> listOrders(String statusText) {
        Integer status = ShopStatusSupport.parseOrderStatus(statusText);
        return orderMapper.findMiniList(miniSessionSupport.currentUserId(), status).stream()
                .map(shopAssembler::toMiniOrder)
                .toList();
    }

    @Transactional
    public MiniOrderModels.OrderVO createOrder(MiniOrderModels.CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }

        Long userId = miniSessionSupport.currentUserId();
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItemEntity> items = new ArrayList<>();

        for (MiniOrderModels.OrderSubmitItem submitItem : request.items()) {
            ProductEntity product = shopEntitySupport.requireProduct(submitItem.productId());
            if (!Boolean.TRUE.equals(product.getOnSale())) {
                throw new BusinessException(product.getName() + " 已下架");
            }
            int reserved = productMapper.decreaseStock(product.getProductCode(), submitItem.quantity());
            if (reserved == 0) {
                throw new BusinessException(product.getName() + " 库存不足");
            }

            OrderItemEntity item = new OrderItemEntity();
            item.setProductCode(product.getProductCode());
            item.setProductName(product.getName());
            item.setProductTag(product.getTag());
            item.setPrice(product.getPrice());
            item.setQuantity(submitItem.quantity());
            items.add(item);

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(submitItem.quantity())));
        }

        AddressEntity address = toAddressEntity(userId, request.address());

        OrderEntity order = new OrderEntity();
        order.setOrderNo(ShopFormatSupport.generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setOrderStatus(ShopStatusSupport.ORDER_STATUS_PENDING_PAY);
        order.setPayStatus(ShopStatusSupport.PAY_STATUS_UNPAID);
        order.setSourceType("小程序");
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(joinAddress(address));
        order.setRemark(request.remark());
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        for (OrderItemEntity item : items) {
            item.setOrderId(order.getId());
            item.setOrderNo(order.getOrderNo());
            orderItemMapper.insert(item);
            cartMapper.deleteByUserIdAndProductCode(userId, item.getProductCode());
        }

        return shopAssembler.toMiniOrder(shopEntitySupport.requireOrder(order.getOrderNo()));
    }

    @Transactional
    public MiniOrderModels.OrderVO updateOrderStatus(String orderNo, String statusText) {
        OrderEntity order = requireOwnedOrder(orderNo);
        int targetStatus = ShopStatusSupport.orderStatusFromText(statusText);

        if (targetStatus == ShopStatusSupport.ORDER_STATUS_COMPLETED) {
            if (order.getOrderStatus() != ShopStatusSupport.ORDER_STATUS_PENDING_RECEIVE) {
                throw new BusinessException("当前订单不是待收货状态");
            }
            order.setOrderStatus(ShopStatusSupport.ORDER_STATUS_COMPLETED);
            orderMapper.updateStatus(order);
        } else if (targetStatus == ShopStatusSupport.ORDER_STATUS_CLOSED) {
            if (order.getOrderStatus() != ShopStatusSupport.ORDER_STATUS_PENDING_PAY) {
                throw new BusinessException("仅待支付订单可关闭");
            }
            int updated = orderMapper.updateOrderStatusIfMatch(
                    order.getOrderNo(),
                    ShopStatusSupport.ORDER_STATUS_PENDING_PAY,
                    ShopStatusSupport.PAY_STATUS_UNPAID,
                    ShopStatusSupport.ORDER_STATUS_CLOSED
            );
            if (updated == 0) {
                OrderEntity latestOrder = shopEntitySupport.requireOrder(order.getOrderNo());
                if (latestOrder.getPayStatus() != null && latestOrder.getPayStatus() == ShopStatusSupport.PAY_STATUS_PAID) {
                    return shopAssembler.toMiniOrder(latestOrder);
                }
                throw new BusinessException("当前订单状态不允许关闭");
            }
            restoreReservedStock(order.getOrderNo());
            scheduleWechatCloseAfterCommit(order.getOrderNo());
        } else {
            throw new BusinessException("当前状态不允许由客户端直接更新");
        }

        return shopAssembler.toMiniOrder(shopEntitySupport.requireOrder(order.getOrderNo()));
    }

    public OrderEntity requireOwnedOrder(String orderNo) {
        OrderEntity order = shopEntitySupport.requireOrder(orderNo);
        if (!order.getUserId().equals(miniSessionSupport.currentUserId())) {
            throw new BusinessException(403, "无权访问该订单");
        }
        return order;
    }

    private AddressEntity toAddressEntity(Long userId, MiniAddressModels.AddressSaveRequest request) {
        AddressEntity entity = new AddressEntity();
        entity.setUserId(userId);
        entity.setReceiverName(request.receiverName());
        entity.setReceiverPhone(request.receiverPhone());
        entity.setProvince(request.province());
        entity.setCity(request.city());
        entity.setDistrict(request.district());
        entity.setDetailAddress(request.detailAddress());
        entity.setIsDefault(false);
        return entity;
    }

    private String joinAddress(AddressEntity entity) {
        return entity.getProvince() + entity.getCity() + entity.getDistrict() + entity.getDetailAddress();
    }

    private void restoreReservedStock(String orderNo) {
        for (OrderItemEntity item : orderItemMapper.findByOrderNo(orderNo)) {
            productMapper.increaseStock(item.getProductCode(), item.getQuantity());
        }
    }

    private void scheduleWechatCloseAfterCommit(String orderNo) {
        if (!wechatPayGatewayService.isEnabled()) {
            return;
        }

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            closeWechatOrderQuietly(orderNo);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                closeWechatOrderQuietly(orderNo);
            }
        });
    }

    private void closeWechatOrderQuietly(String orderNo) {
        try {
            wechatPayGatewayService.closeOrder(orderNo);
        } catch (BusinessException exception) {
            log.warn("Failed to close Wechat pay order after local order close, orderNo={}", orderNo, exception);
        }
    }
}
