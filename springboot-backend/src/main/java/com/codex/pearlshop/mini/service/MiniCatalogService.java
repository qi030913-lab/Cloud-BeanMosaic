package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniCatalogModels;
import com.codex.pearlshop.persistence.mapper.CategoryMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MiniCatalogService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final ShopAssembler shopAssembler;
    private final ShopEntitySupport shopEntitySupport;

    public MiniCatalogService(CategoryMapper categoryMapper,
                              ProductMapper productMapper,
                              ShopAssembler shopAssembler,
                              ShopEntitySupport shopEntitySupport) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.shopAssembler = shopAssembler;
        this.shopEntitySupport = shopEntitySupport;
    }

    public List<MiniCatalogModels.CategoryVO> listCategories() {
        return categoryMapper.findAll().stream()
                .map(item -> new MiniCatalogModels.CategoryVO(item.getCategoryCode(), item.getName(), item.getDescription()))
                .toList();
    }

    public List<MiniCatalogModels.ProductVO> listProducts(String categoryId, String keyword) {
        return productMapper.findMiniList(ShopFormatSupport.emptyToNull(categoryId), ShopFormatSupport.emptyToNull(keyword)).stream()
                .map(shopAssembler::toMiniProduct)
                .toList();
    }

    public MiniCatalogModels.ProductDetailVO getProductDetail(String productId) {
        return shopAssembler.toMiniProductDetail(
                shopEntitySupport.requireProduct(ShopFormatSupport.emptyToNull(productId))
        );
    }
}
