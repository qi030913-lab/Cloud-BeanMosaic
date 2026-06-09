package com.codex.pearlshop.shop.support;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.OrderMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import org.springframework.stereotype.Component;

@Component
public class ShopEntitySupport {

    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public ShopEntitySupport(ProductMapper productMapper, OrderMapper orderMapper) {
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
    }

    public ProductEntity requireProduct(String productCode) {
        ProductEntity product = productMapper.findByCode(productCode);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    public OrderEntity requireOrder(String orderNo) {
        OrderEntity order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
}
