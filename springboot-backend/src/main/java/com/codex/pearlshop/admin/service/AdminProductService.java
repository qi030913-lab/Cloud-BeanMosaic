package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.persistence.mapper.CategoryMapper;
import com.codex.pearlshop.persistence.entity.ProductEntity;
import com.codex.pearlshop.persistence.mapper.ProductMapper;
import com.codex.pearlshop.shop.support.PageWindow;
import com.codex.pearlshop.shop.support.ShopAssembler;
import com.codex.pearlshop.shop.support.ShopEntitySupport;
import com.codex.pearlshop.shop.support.ShopFormatSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AdminProductService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final ShopEntitySupport shopEntitySupport;
    private final ShopAssembler shopAssembler;

    public AdminProductService(CategoryMapper categoryMapper,
                               ProductMapper productMapper,
                               ShopEntitySupport shopEntitySupport,
                               ShopAssembler shopAssembler) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.shopEntitySupport = shopEntitySupport;
        this.shopAssembler = shopAssembler;
    }

    public List<AdminModels.CategoryVO> listCategories() {
        return categoryMapper.findAll().stream()
                .map(item -> new AdminModels.CategoryVO(item.getCategoryCode(), item.getName(), item.getDescription()))
                .toList();
    }

    public PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        PageWindow window = PageWindow.of(pageNum, pageSize);
        String normalizedKeyword = ShopFormatSupport.emptyToNull(keyword);
        String normalizedCategory = ShopFormatSupport.emptyToNull(category);
        String normalizedStatus = ShopFormatSupport.emptyToNull(status);
        long total = productMapper.countAdminList(normalizedKeyword, normalizedCategory, normalizedStatus);
        return new PageResponse<>(
                total,
                window.pageNum(),
                window.pageSize(),
                productMapper.findAdminList(normalizedKeyword, normalizedCategory, normalizedStatus, window.offset(), window.pageSize()).stream()
                        .map(shopAssembler::toAdminProduct)
                        .toList()
        );
    }

    @Transactional
    public AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        ProductEntity entity = StringUtils.hasText(request.id()) ? productMapper.findByCode(request.id()) : null;
        boolean create = entity == null;
        if (create) {
            entity = new ProductEntity();
            entity.setProductCode(ShopFormatSupport.generateProductCode(request.categoryId()));
        }

        entity.setCategoryCode(request.categoryId());
        entity.setName(request.name());
        entity.setDescription(request.desc());
        entity.setDetailImageUrl(ShopFormatSupport.emptyToNull(request.detailImageUrl()));
        entity.setDetailContent(ShopFormatSupport.emptyToNull(request.detailContent()));
        entity.setPrice(ShopFormatSupport.parsePrice(request.price()));
        entity.setStock(request.stock());
        entity.setSales(request.sales());
        entity.setTag(request.tag());
        entity.setOnSale(request.onSale());

        if (create) {
            productMapper.insert(entity);
        } else {
            productMapper.update(entity);
        }

        return shopAssembler.toAdminProduct(shopEntitySupport.requireProduct(entity.getProductCode()));
    }

    @Transactional
    public AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        productMapper.updateOnSale(request.id(), request.onSale());
        return shopAssembler.toAdminProduct(shopEntitySupport.requireProduct(request.id()));
    }

    @Transactional
    public AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        productMapper.updateStock(request.id(), request.stock());
        return shopAssembler.toAdminProduct(shopEntitySupport.requireProduct(request.id()));
    }
}
