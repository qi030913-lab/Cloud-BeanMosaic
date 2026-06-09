package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniCartModels;
import com.codex.pearlshop.persistence.entity.CartItemEntity;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.CartMapper;
import com.codex.pearlshop.shop.support.MiniSessionSupport;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MiniCartService {

    private final CartMapper cartMapper;
    private final MiniSessionSupport miniSessionSupport;
    private final ShopEntitySupport shopEntitySupport;
    private final ShopAssembler shopAssembler;

    public MiniCartService(CartMapper cartMapper,
                           MiniSessionSupport miniSessionSupport,
                           ShopEntitySupport shopEntitySupport,
                           ShopAssembler shopAssembler) {
        this.cartMapper = cartMapper;
        this.miniSessionSupport = miniSessionSupport;
        this.shopEntitySupport = shopEntitySupport;
        this.shopAssembler = shopAssembler;
    }

    public MiniCartModels.CartListVO getCart() {
        return shopAssembler.toMiniCartList(cartMapper.findByUserId(miniSessionSupport.currentUserId()));
    }

    @Transactional
    public MiniCartModels.CartListVO addCartItem(String productCode, int quantity) {
        ProductEntity product = shopEntitySupport.requireProduct(productCode);
        if (!Boolean.TRUE.equals(product.getOnSale())) {
            throw new BusinessException("商品已下架");
        }

        Long userId = miniSessionSupport.currentUserId();
        CartItemEntity existing = cartMapper.findByUserIdAndProductCode(userId, productCode);
        if (existing == null) {
            cartMapper.insert(userId, productCode, quantity);
        } else {
            cartMapper.updateQuantity(userId, productCode, existing.getQuantity() + quantity);
        }
        return getCart();
    }

    @Transactional
    public MiniCartModels.CartListVO updateCartItem(String productCode, int quantity) {
        shopEntitySupport.requireProduct(productCode);
        Long userId = miniSessionSupport.currentUserId();
        if (quantity <= 0) {
            cartMapper.deleteByUserIdAndProductCode(userId, productCode);
        } else {
            CartItemEntity existing = cartMapper.findByUserIdAndProductCode(userId, productCode);
            if (existing == null) {
                cartMapper.insert(userId, productCode, quantity);
            } else {
                cartMapper.updateQuantity(userId, productCode, quantity);
            }
        }
        return getCart();
    }
}
