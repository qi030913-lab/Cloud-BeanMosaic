package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.shop.support.PageWindow;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import com.codex.pearlshop.shop.support.ShopStatusSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminOrderService {

    private final OrderMapper orderMapper;
    private final ShopEntitySupport shopEntitySupport;
    private final ShopAssembler shopAssembler;

    public AdminOrderService(OrderMapper orderMapper,
                             ShopEntitySupport shopEntitySupport,
                             ShopAssembler shopAssembler) {
        this.orderMapper = orderMapper;
        this.shopEntitySupport = shopEntitySupport;
        this.shopAssembler = shopAssembler;
    }

    public PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        PageWindow window = PageWindow.of(pageNum, pageSize);
        String normalizedKeyword = ShopFormatSupport.emptyToNull(keyword);
        Integer payStatusCode = ShopFormatSupport.emptyToNull(payStatus) == null ? null : ShopStatusSupport.payStatusFromText(payStatus);
        Integer orderStatusCode = ShopStatusSupport.parseOrderStatus(orderStatus);
        long total = orderMapper.countAdminList(normalizedKeyword, payStatusCode, orderStatusCode);
        return new PageResponse<>(
                total,
                window.pageNum(),
                window.pageSize(),
                orderMapper.findAdminList(normalizedKeyword, payStatusCode, orderStatusCode, window.offset(), window.pageSize()).stream()
                        .map(shopAssembler::toAdminOrder)
                        .toList()
        );
    }

    public AdminModels.OrderStatusTrendVO orderTrend() {
        return new AdminModels.OrderStatusTrendVO(
                List.of("05-31", "06-01", "06-02", "06-03", "06-04", "06-05", "06-06"),
                List.of(12, 9, 15, 8, 10, 11, 14),
                List.of(24, 28, 22, 31, 27, 29, 26),
                List.of(18, 21, 24, 22, 26, 23, 25),
                List.of(82, 95, 88, 102, 106, 118, 127)
        );
    }

    @Transactional
    public AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        OrderEntity order = shopEntitySupport.requireOrder(request.orderNo());
        if (order.getOrderStatus() != ShopStatusSupport.ORDER_STATUS_PENDING_SHIP) {
            throw new BusinessException("当前订单不是待发货状态");
        }
        order.setOrderStatus(ShopStatusSupport.ORDER_STATUS_PENDING_RECEIVE);
        order.setDeliverTime(java.time.LocalDateTime.now());
        order.setLogisticsCompany(request.logisticsCompany());
        order.setLogisticsNo(request.logisticsNo());
        orderMapper.updateStatus(order);
        return shopAssembler.toAdminOrder(shopEntitySupport.requireOrder(order.getOrderNo()));
    }
}
