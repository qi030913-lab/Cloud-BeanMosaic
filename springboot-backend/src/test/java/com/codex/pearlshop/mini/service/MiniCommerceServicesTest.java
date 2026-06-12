package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniSessionUser;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import com.codex.pearlshop.mini.model.MiniAddressModels;
import com.codex.pearlshop.mini.model.MiniOrderModels;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import com.codex.pearlshop.persistence.entity.AddressEntity;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.OrderItemEntity;
import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.AddressMapper;
import com.codex.pearlshop.persistence.mapper.CartMapper;
import com.codex.pearlshop.persistence.mapper.OrderItemMapper;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.persistence.mapper.PayTransactionMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import com.codex.pearlshop.shop.support.MiniSessionSupport;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.model.TransactionAmount;
import com.wechat.pay.java.service.payments.model.TransactionPayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MiniCommerceServicesTest {

    @Mock
    private ProductMapper productMapper;
    @Mock
    private AddressMapper addressMapper;
    @Mock
    private CartMapper cartMapper;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PayTransactionMapper payTransactionMapper;
    @Mock
    private WechatPayGatewayService wechatPayGatewayService;

    private MiniAddressService miniAddressService;
    private MiniOrderService miniOrderService;
    private PaymentLifecycleService paymentLifecycleService;
    private MiniPaymentService miniPaymentService;

    @BeforeEach
    void setUp() {
        MiniSessionSupport miniSessionSupport = new MiniSessionSupport();
        ShopEntitySupport shopEntitySupport = new ShopEntitySupport(productMapper, orderMapper);
        ShopAssembler shopAssembler = new ShopAssembler(orderItemMapper);

        miniAddressService = new MiniAddressService(addressMapper, miniSessionSupport, shopAssembler);
        miniOrderService = new MiniOrderService(
                cartMapper,
                orderMapper,
                orderItemMapper,
                productMapper,
                miniSessionSupport,
                shopEntitySupport,
                shopAssembler,
                wechatPayGatewayService
        );
        paymentLifecycleService = new PaymentLifecycleService(
                orderMapper,
                orderItemMapper,
                productMapper,
                userMapper,
                payTransactionMapper,
                shopEntitySupport
        );
        miniPaymentService = new MiniPaymentService(
                payTransactionMapper,
                miniSessionSupport,
                miniOrderService,
                wechatPayGatewayService,
                paymentLifecycleService
        );

        MiniUserContext.set(new MiniSessionUser(1L, "openid-1"));
    }

    @AfterEach
    void tearDown() {
        MiniUserContext.clear();
    }

    @Test
    void createOrderUsesSubmittedAddressAndDoesNotIncreaseOrderCount() {
        ProductEntity product = new ProductEntity();
        product.setProductCode("prod-1");
        product.setName("测试商品");
        product.setPrice(new BigDecimal("19.90"));
        product.setStock(10);
        product.setTag("热卖");
        product.setOnSale(true);

        when(productMapper.findByCode("prod-1")).thenReturn(product);
        when(productMapper.decreaseStock("prod-1", 2)).thenReturn(1);
        doAnswer(invocation -> {
            OrderEntity order = invocation.getArgument(0);
            order.setId(99L);
            return 1;
        }).when(orderMapper).insert(any(OrderEntity.class));
        when(orderMapper.findByOrderNo(anyString())).thenAnswer(invocation -> {
            String orderNo = invocation.getArgument(0);
            OrderEntity order = new OrderEntity();
            order.setId(99L);
            order.setOrderNo(orderNo);
            order.setUserId(1L);
            order.setPayAmount(new BigDecimal("39.80"));
            order.setOrderStatus(0);
            order.setPayStatus(0);
            order.setReceiverName("李四");
            order.setReceiverPhone("13800000000");
            order.setReceiverAddress("上海市浦东新区张江路99号");
            order.setCreatedAt(LocalDateTime.of(2026, 6, 9, 10, 0));
            return order;
        });
        when(orderItemMapper.findByOrderNo(anyString())).thenReturn(List.of(buildOrderItem()));

        MiniOrderModels.CreateOrderRequest request = new MiniOrderModels.CreateOrderRequest(
                List.of(new MiniOrderModels.OrderSubmitItem("prod-1", 2)),
                new MiniAddressModels.AddressSaveRequest("李四", "13800000000", "上海市", "上海市", "浦东新区", "张江路99号"),
                "测试备注"
        );

        MiniOrderModels.OrderVO orderVO = miniOrderService.createOrder(request);

        ArgumentCaptor<OrderEntity> orderCaptor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderMapper).insert(orderCaptor.capture());
        OrderEntity savedOrder = orderCaptor.getValue();
        assertEquals("李四", savedOrder.getReceiverName());
        assertEquals("13800000000", savedOrder.getReceiverPhone());
        assertEquals("上海市上海市浦东新区张江路99号", savedOrder.getReceiverAddress());
        verify(productMapper).decreaseStock("prod-1", 2);
        verify(userMapper, never()).increaseOrderCount(anyLong());
        assertEquals("李四", orderVO.receiver());
        assertEquals("13800000000", orderVO.receiverPhone());
        assertTrue(orderVO.address().contains("张江路99号"));
    }

    @Test
    void saveDefaultAddressUpdatesExistingDefaultInsteadOfInsertingDuplicate() {
        AddressEntity existing = new AddressEntity();
        existing.setId(12L);
        existing.setUserId(1L);
        existing.setIsDefault(true);

        when(addressMapper.findDefaultByUserId(1L)).thenReturn(existing);

        MiniAddressModels.AddressVO addressVO = miniAddressService.saveDefaultAddress(
                new MiniAddressModels.AddressSaveRequest("王五", "13900000000", "浙江省", "杭州市", "西湖区", "古墩路1号")
        );

        verify(addressMapper).clearDefault(1L);
        verify(addressMapper).update(existing);
        verify(addressMapper, never()).insert(any(AddressEntity.class));
        assertEquals(12L, addressVO.id());
        assertEquals("王五", addressVO.receiverName());
        assertEquals(Boolean.TRUE, addressVO.isDefault());
    }

    @Test
    void markOrderPaidIncreasesOrderCountAfterPayment() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090001");
        order.setUserId(7L);
        order.setPayAmount(new BigDecimal("39.80"));
        order.setOrderStatus(0);
        order.setPayStatus(0);

        OrderItemEntity orderItem = buildOrderItem();
        orderItem.setQuantity(2);

        PayTransactionEntity transaction = new PayTransactionEntity();
        transaction.setOrderNo("202606090001");
        transaction.setPrepayId("prepay-id");

        when(orderItemMapper.findByOrderNo("202606090001")).thenReturn(List.of(orderItem));
        when(orderMapper.updatePaymentStatusIfMatch(anyString(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(1);

        paymentLifecycleService.markOrderPaid(
                order,
                transaction,
                "openid-7",
                "wx-tx-1",
                "SUCCESS",
                LocalDateTime.of(2026, 6, 9, 12, 0),
                "{\"event\":\"paid\"}"
        );

        verify(orderMapper).updatePaymentStatusIfMatch(
                "202606090001",
                0,
                0,
                1,
                1,
                LocalDateTime.of(2026, 6, 9, 12, 0)
        );
        verify(productMapper).increaseSales("prod-1", 2);
        verify(userMapper).increaseOrderCount(7L);
        verify(payTransactionMapper).update(transaction);
        assertEquals(1, order.getPayStatus());
        assertEquals(1, order.getOrderStatus());
        assertNotNull(order.getPayTime());
    }

    @Test
    void handlePaymentNotifyMarksOrderPaidWhenTradeSucceeds() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090002");
        order.setUserId(8L);
        order.setPayAmount(new BigDecimal("39.80"));
        order.setOrderStatus(0);
        order.setPayStatus(0);

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setProductCode("prod-2");
        orderItem.setProductName("测试礼装");
        orderItem.setQuantity(1);

        PayTransactionEntity payment = new PayTransactionEntity();
        payment.setOrderNo("202606090002");
        payment.setPrepayId("prepay-2");
        payment.setPayStatus(0);

        Transaction transaction = buildTransaction(
                "202606090002",
                "wx-tx-2",
                "openid-8",
                3980,
                Transaction.TradeStateEnum.SUCCESS,
                "2026-06-09T12:30:00+08:00"
        );

        when(wechatPayGatewayService.parseTransaction(any(), anyString())).thenReturn(transaction);
        when(orderMapper.findByOrderNo("202606090002")).thenReturn(order);
        when(payTransactionMapper.findByOrderNo("202606090002")).thenReturn(payment);
        when(orderItemMapper.findByOrderNo("202606090002")).thenReturn(List.of(orderItem));
        when(orderMapper.updatePaymentStatusIfMatch(anyString(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(1);

        miniPaymentService.handlePaymentNotify(
                new MiniPaymentModels.PaymentNotifyHeaders("serial-1", "nonce-1", "sig-1", "1717921800", "RSA"),
                "{\"event\":\"pay.success\"}"
        );

        verify(orderMapper).updatePaymentStatusIfMatch(
                "202606090002",
                0,
                0,
                1,
                1,
                LocalDateTime.of(2026, 6, 9, 12, 30)
        );
        verify(productMapper).increaseSales("prod-2", 1);
        verify(userMapper).increaseOrderCount(8L);
        verify(payTransactionMapper).update(payment);
        assertEquals(1, order.getPayStatus());
        assertEquals(1, order.getOrderStatus());
        assertNotNull(order.getPayTime());
    }

    @Test
    void handlePaymentNotifyIgnoresDuplicatePaidTransaction() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090003");
        order.setUserId(9L);
        order.setPayAmount(new BigDecimal("19.90"));
        order.setOrderStatus(0);
        order.setPayStatus(0);

        PayTransactionEntity payment = new PayTransactionEntity();
        payment.setOrderNo("202606090003");
        payment.setPayStatus(1);

        Transaction transaction = buildTransaction(
                "202606090003",
                "wx-tx-3",
                "openid-9",
                1990,
                Transaction.TradeStateEnum.SUCCESS,
                "2026-06-09T13:00:00+08:00"
        );

        when(wechatPayGatewayService.parseTransaction(any(), anyString())).thenReturn(transaction);
        when(orderMapper.findByOrderNo("202606090003")).thenReturn(order);
        when(payTransactionMapper.findByOrderNo("202606090003")).thenReturn(payment);

        miniPaymentService.handlePaymentNotify(
                new MiniPaymentModels.PaymentNotifyHeaders("serial-2", "nonce-2", "sig-2", "1717923600", "RSA"),
                "{\"event\":\"pay.success.dup\"}"
        );

        verify(orderMapper, never()).updateStatus(any(OrderEntity.class));
        verify(orderMapper, never()).updatePaymentStatusIfMatch(anyString(), anyInt(), anyInt(), anyInt(), anyInt(), any());
        verify(userMapper, never()).increaseOrderCount(anyLong());
        verify(payTransactionMapper, never()).update(any(PayTransactionEntity.class));
        verify(productMapper, never()).decreaseStock(anyString(), any());
        verify(productMapper, never()).increaseSales(anyString(), any());
    }

    @Test
    void markOrderPaidTreatsConcurrentPaidTransitionAsIdempotent() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090005");
        order.setUserId(11L);
        order.setPayAmount(new BigDecimal("19.90"));
        order.setOrderStatus(0);
        order.setPayStatus(0);

        PayTransactionEntity transaction = new PayTransactionEntity();
        transaction.setOrderNo("202606090005");
        transaction.setPrepayId("prepay-5");

        OrderEntity paidOrder = new OrderEntity();
        paidOrder.setOrderNo("202606090005");
        paidOrder.setUserId(11L);
        paidOrder.setPayAmount(new BigDecimal("19.90"));
        paidOrder.setOrderStatus(1);
        paidOrder.setPayStatus(1);

        when(orderMapper.updatePaymentStatusIfMatch(anyString(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(0);
        when(orderMapper.findByOrderNo("202606090005")).thenReturn(paidOrder);

        paymentLifecycleService.markOrderPaid(
                order,
                transaction,
                "openid-11",
                "wx-tx-5",
                "SUCCESS",
                LocalDateTime.of(2026, 6, 9, 14, 0),
                "{\"event\":\"paid.concurrent\"}"
        );

        verify(orderItemMapper, never()).findByOrderNo(anyString());
        verify(productMapper, never()).decreaseStock(anyString(), any());
        verify(productMapper, never()).increaseSales(anyString(), any());
        verify(userMapper, never()).increaseOrderCount(anyLong());
        verify(payTransactionMapper, never()).update(any(PayTransactionEntity.class));
    }

    @Test
    void closePendingOrderRestoresReservedStock() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090006");
        order.setUserId(1L);
        order.setPayAmount(new BigDecimal("39.80"));
        order.setOrderStatus(0);
        order.setPayStatus(0);
        order.setCreatedAt(LocalDateTime.of(2026, 6, 9, 15, 0));

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setOrderNo("202606090006");
        orderItem.setProductCode("prod-6");
        orderItem.setQuantity(2);
        orderItem.setProductName("测试补货");
        orderItem.setProductTag("补货");
        orderItem.setPrice(new BigDecimal("19.90"));

        when(orderMapper.findByOrderNo("202606090006")).thenReturn(order);
        when(orderMapper.updateOrderStatusIfMatch("202606090006", 0, 0, 4)).thenReturn(1);
        when(orderItemMapper.findByOrderNo("202606090006")).thenReturn(List.of(orderItem));

        miniOrderService.updateOrderStatus("202606090006", "已关闭");

        verify(productMapper).increaseStock("prod-6", 2);
        verify(orderMapper).updateOrderStatusIfMatch("202606090006", 0, 0, 4);
        verify(wechatPayGatewayService, never()).closeOrder(anyString());
    }

    @Test
    void closePendingOrderKeepsLocalCloseWhenWechatCloseFails() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090007");
        order.setUserId(1L);
        order.setPayAmount(new BigDecimal("39.80"));
        order.setOrderStatus(0);
        order.setPayStatus(0);
        order.setCreatedAt(LocalDateTime.of(2026, 6, 9, 16, 0));

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setOrderNo("202606090007");
        orderItem.setProductCode("prod-7");
        orderItem.setQuantity(1);
        orderItem.setProductName("测试补货");
        orderItem.setProductTag("补货");
        orderItem.setPrice(new BigDecimal("39.80"));

        when(orderMapper.findByOrderNo("202606090007")).thenReturn(order);
        when(orderMapper.updateOrderStatusIfMatch("202606090007", 0, 0, 4)).thenReturn(1);
        when(orderItemMapper.findByOrderNo("202606090007")).thenReturn(List.of(orderItem));
        when(wechatPayGatewayService.isEnabled()).thenReturn(true);
        doThrow(new BusinessException(500, "关闭微信支付订单失败")).when(wechatPayGatewayService).closeOrder("202606090007");

        miniOrderService.updateOrderStatus("202606090007", "已关闭");

        verify(orderMapper).updateOrderStatusIfMatch("202606090007", 0, 0, 4);
        verify(productMapper).increaseStock("prod-7", 1);
        verify(wechatPayGatewayService).closeOrder("202606090007");
    }

    @Test
    void handlePaymentNotifyRejectsAmountMismatch() {
        OrderEntity order = new OrderEntity();
        order.setOrderNo("202606090004");
        order.setUserId(10L);
        order.setPayAmount(new BigDecimal("39.80"));
        order.setOrderStatus(0);
        order.setPayStatus(0);

        Transaction transaction = buildTransaction(
                "202606090004",
                "wx-tx-4",
                "openid-10",
                3800,
                Transaction.TradeStateEnum.SUCCESS,
                "2026-06-09T13:30:00+08:00"
        );

        when(wechatPayGatewayService.parseTransaction(any(), anyString())).thenReturn(transaction);
        when(orderMapper.findByOrderNo("202606090004")).thenReturn(order);

        assertThrows(
                BusinessException.class,
                () -> miniPaymentService.handlePaymentNotify(
                        new MiniPaymentModels.PaymentNotifyHeaders("serial-3", "nonce-3", "sig-3", "1717925400", "RSA"),
                        "{\"event\":\"pay.mismatch\"}"
                )
        );

        verify(payTransactionMapper, never()).findByOrderNo(anyString());
        verify(orderMapper, never()).updateStatus(any(OrderEntity.class));
        verify(userMapper, never()).increaseOrderCount(anyLong());
    }

    private OrderItemEntity buildOrderItem() {
        OrderItemEntity item = new OrderItemEntity();
        item.setOrderId(99L);
        item.setOrderNo("202606090001");
        item.setProductCode("prod-1");
        item.setProductName("测试商品");
        item.setProductTag("热卖");
        item.setPrice(new BigDecimal("19.90"));
        item.setQuantity(1);
        return item;
    }

    private Transaction buildTransaction(String orderNo,
                                         String transactionId,
                                         String openId,
                                         Integer totalFen,
                                         Transaction.TradeStateEnum tradeState,
                                         String successTime) {
        Transaction transaction = new Transaction();
        transaction.setOutTradeNo(orderNo);
        transaction.setTransactionId(transactionId);
        transaction.setTradeState(tradeState);
        transaction.setSuccessTime(successTime);

        TransactionPayer payer = new TransactionPayer();
        payer.setOpenid(openId);
        transaction.setPayer(payer);

        TransactionAmount amount = new TransactionAmount();
        amount.setTotal(totalFen);
        transaction.setAmount(amount);
        return transaction;
    }
}
