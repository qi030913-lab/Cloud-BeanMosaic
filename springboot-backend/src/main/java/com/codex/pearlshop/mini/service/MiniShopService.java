package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniAddressModels;
import com.codex.pearlshop.mini.model.MiniAuthModels;
import com.codex.pearlshop.mini.model.MiniCartModels;
import com.codex.pearlshop.mini.model.MiniCatalogModels;
import com.codex.pearlshop.mini.model.MiniOrderModels;
import com.codex.pearlshop.mini.model.MiniPaymentModels;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MiniShopService {

    private final WechatMiniLoginService wechatMiniLoginService;
    private final MiniCatalogService miniCatalogService;
    private final MiniCartService miniCartService;
    private final MiniAddressService miniAddressService;
    private final MiniOrderService miniOrderService;
    private final MiniPaymentService miniPaymentService;

    public MiniShopService(WechatMiniLoginService wechatMiniLoginService,
                           MiniCatalogService miniCatalogService,
                           MiniCartService miniCartService,
                           MiniAddressService miniAddressService,
                           MiniOrderService miniOrderService,
                           MiniPaymentService miniPaymentService) {
        this.wechatMiniLoginService = wechatMiniLoginService;
        this.miniCatalogService = miniCatalogService;
        this.miniCartService = miniCartService;
        this.miniAddressService = miniAddressService;
        this.miniOrderService = miniOrderService;
        this.miniPaymentService = miniPaymentService;
    }

    public MiniAuthModels.LoginVO login(MiniAuthModels.LoginRequest request) {
        return wechatMiniLoginService.login(request.code());
    }

    public List<MiniCatalogModels.CategoryVO> listCategories() {
        return miniCatalogService.listCategories();
    }

    public List<MiniCatalogModels.ProductVO> listProducts(String categoryId, String keyword) {
        return miniCatalogService.listProducts(categoryId, keyword);
    }

    public MiniCatalogModels.ProductDetailVO getProductDetail(String productId) {
        return miniCatalogService.getProductDetail(productId);
    }

    public MiniCartModels.CartListVO getCart() {
        return miniCartService.getCart();
    }

    public MiniCartModels.CartListVO addCart(MiniCartModels.CartAddRequest request) {
        return miniCartService.addCartItem(request.productId(), request.quantity());
    }

    public MiniCartModels.CartListVO updateCart(MiniCartModels.CartUpdateRequest request) {
        return miniCartService.updateCartItem(request.productId(), request.quantity());
    }

    public MiniAddressModels.AddressVO getDefaultAddress() {
        return miniAddressService.getDefaultAddress();
    }

    public MiniAddressModels.AddressVO saveAddress(MiniAddressModels.AddressSaveRequest request) {
        return miniAddressService.saveDefaultAddress(request);
    }

    public MiniOrderModels.OrderVO createOrder(MiniOrderModels.CreateOrderRequest request) {
        return miniOrderService.createOrder(request);
    }

    public List<MiniOrderModels.OrderVO> listOrders(String status) {
        return miniOrderService.listOrders(status);
    }

    public MiniOrderModels.OrderVO updateOrderStatus(MiniOrderModels.OrderStatusUpdateRequest request) {
        return miniOrderService.updateOrderStatus(request.resolvedOrderNo(), request.status());
    }

    public MiniPaymentModels.PayPrepareVO unifiedOrder(MiniPaymentModels.PayUnifiedOrderRequest request) {
        return miniPaymentService.unifiedOrder(request.resolvedOrderNo());
    }

    public void handlePaymentNotify(MiniPaymentModels.PaymentNotifyHeaders headers, String body) {
        miniPaymentService.handlePaymentNotify(headers, body);
    }
}
