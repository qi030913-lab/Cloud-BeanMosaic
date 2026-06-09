package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.persistence.mapper.CategoryMapper;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MiniCatalogService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final ShopAssembler shopAssembler;

    public MiniCatalogService(CategoryMapper categoryMapper,
                              ProductMapper productMapper,
                              ShopAssembler shopAssembler) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.shopAssembler = shopAssembler;
    }

    public List<MiniModels.CategoryVO> listCategories() {
        return categoryMapper.findAll().stream()
                .map(item -> new MiniModels.CategoryVO(item.getCategoryCode(), item.getName(), item.getDescription()))
                .toList();
    }

    public List<MiniModels.ProductVO> listProducts(String categoryId, String keyword) {
        return productMapper.findMiniList(ShopFormatSupport.emptyToNull(categoryId), ShopFormatSupport.emptyToNull(keyword)).stream()
                .map(shopAssembler::toMiniProduct)
                .toList();
    }
}
