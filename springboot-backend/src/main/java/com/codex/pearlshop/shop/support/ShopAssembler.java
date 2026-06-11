package com.codex.pearlshop.shop.support;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.mini.model.MiniAddressModels;
import com.codex.pearlshop.mini.model.MiniCartModels;
import com.codex.pearlshop.mini.model.MiniCatalogModels;
import com.codex.pearlshop.mini.model.MiniOrderModels;
import com.codex.pearlshop.persistence.entity.AddressEntity;
import com.codex.pearlshop.persistence.entity.CartItemEntity;
import com.codex.pearlshop.persistence.entity.OrderEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.OrderItemMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ShopAssembler {

    private final OrderItemMapper orderItemMapper;

    public ShopAssembler(OrderItemMapper orderItemMapper) {
        this.orderItemMapper = orderItemMapper;
    }

    public MiniCatalogModels.ProductVO toMiniProduct(ProductEntity entity) {
        return new MiniCatalogModels.ProductVO(
                entity.getProductCode(),
                entity.getCategoryCode(),
                entity.getCategoryName(),
                entity.getName(),
                entity.getDescription(),
                entity.getDetailImageUrl(),
                entity.getDetailContent(),
                ShopFormatSupport.formatAmount(entity.getPrice()),
                entity.getStock(),
                entity.getSales(),
                entity.getTag(),
                ShopStatusSupport.buildProductStatus(entity)
        );
    }

    public MiniCatalogModels.ProductDetailVO toMiniProductDetail(ProductEntity entity) {
        return new MiniCatalogModels.ProductDetailVO(
                entity.getProductCode(),
                entity.getCategoryCode(),
                entity.getCategoryName(),
                entity.getName(),
                entity.getDescription(),
                entity.getDetailImageUrl(),
                entity.getDetailContent(),
                ShopFormatSupport.formatAmount(entity.getPrice()),
                entity.getStock(),
                entity.getSales(),
                entity.getTag(),
                ShopStatusSupport.buildProductStatus(entity)
        );
    }

    public MiniCartModels.CartListVO toMiniCartList(List<CartItemEntity> entities) {
        List<MiniCartModels.CartItemVO> items = entities.stream()
                .map(item -> new MiniCartModels.CartItemVO(
                        item.getProductCode(),
                        item.getCategoryCode(),
                        item.getCategoryName(),
                        item.getName(),
                        item.getDescription(),
                        ShopFormatSupport.formatAmount(item.getPrice()),
                        item.getStock(),
                        item.getSales(),
                        item.getTag(),
                        item.getQuantity()
                ))
                .toList();

        int count = entities.stream().mapToInt(CartItemEntity::getQuantity).sum();
        BigDecimal amount = entities.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new MiniCartModels.CartListVO(items, new MiniCartModels.CartSummaryVO(count, ShopFormatSupport.formatAmount(amount)));
    }

    public MiniAddressModels.AddressVO toMiniAddress(AddressEntity entity) {
        return new MiniAddressModels.AddressVO(
                entity.getId(),
                entity.getReceiverName(),
                entity.getReceiverPhone(),
                entity.getProvince(),
                entity.getCity(),
                entity.getDistrict(),
                entity.getDetailAddress(),
                entity.getIsDefault()
        );
    }

    public MiniOrderModels.OrderVO toMiniOrder(OrderEntity order) {
        List<MiniOrderModels.OrderItemVO> items = orderItemMapper.findByOrderNo(order.getOrderNo()).stream()
                .map(item -> new MiniOrderModels.OrderItemVO(
                        item.getProductCode(),
                        item.getProductName(),
                        ShopFormatSupport.formatAmount(item.getPrice()),
                        item.getQuantity(),
                        item.getProductTag()
                ))
                .toList();

        return new MiniOrderModels.OrderVO(
                order.getOrderNo(),
                order.getOrderNo(),
                ShopStatusSupport.orderStatusText(order.getOrderStatus()),
                ShopStatusSupport.payStatusText(order.getPayStatus()),
                ShopFormatSupport.formatAmount(order.getPayAmount()),
                ShopFormatSupport.formatDate(order.getCreatedAt()),
                order.getReceiverName(),
                order.getReceiverPhone(),
                order.getReceiverAddress(),
                items
        );
    }

    public AdminModels.ProductPageItemVO toAdminProduct(ProductEntity entity) {
        return new AdminModels.ProductPageItemVO(
                entity.getProductCode(),
                entity.getCategoryCode(),
                entity.getCategoryName(),
                entity.getName(),
                entity.getDescription(),
                entity.getDetailImageUrl(),
                entity.getDetailContent(),
                ShopFormatSupport.formatAmount(entity.getPrice()),
                entity.getStock(),
                entity.getSales(),
                entity.getTag(),
                entity.getOnSale(),
                ShopStatusSupport.buildProductStatus(entity)
        );
    }

    public AdminModels.OrderPageItemVO toAdminOrder(OrderEntity order) {
        String summary = orderItemMapper.findByOrderNo(order.getOrderNo()).stream()
                .map(item -> item.getProductName() + " x" + item.getQuantity())
                .reduce((left, right) -> left + ", " + right)
                .orElse("");

        return new AdminModels.OrderPageItemVO(
                order.getOrderNo(),
                order.getReceiverName(),
                order.getReceiverPhone(),
                summary,
                ShopFormatSupport.formatAmount(order.getPayAmount()),
                ShopStatusSupport.payStatusText(order.getPayStatus()),
                ShopStatusSupport.orderStatusText(order.getOrderStatus()),
                ShopFormatSupport.formatDate(order.getCreatedAt()),
                order.getReceiverAddress()
        );
    }
}
