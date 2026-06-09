package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniModels;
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

    public MiniModels.LoginVO login(MiniModels.LoginRequest request) {
        return wechatMiniLoginService.login(request.code());
    }

    public List<MiniModels.CategoryVO> listCategories() {
        return miniCatalogService.listCategories();
    }

    public List<MiniModels.ProductVO> listProducts(String categoryId, String keyword) {
        return miniCatalogService.listProducts(categoryId, keyword);
    }

    public MiniModels.CartListVO getCart() {
        return miniCartService.getCart();
    }

    public MiniModels.CartListVO addCart(MiniModels.CartAddRequest request) {
        return miniCartService.addCartItem(request.productId(), request.quantity());
    }

    public MiniModels.CartListVO updateCart(MiniModels.CartUpdateRequest request) {
        return miniCartService.updateCartItem(request.productId(), request.quantity());
    }

    public MiniModels.AddressVO getDefaultAddress() {
        return miniAddressService.getDefaultAddress();
    }

    public MiniModels.AddressVO saveAddress(MiniModels.AddressSaveRequest request) {
        return miniAddressService.saveDefaultAddress(request);
    }

    public MiniModels.OrderVO createOrder(MiniModels.CreateOrderRequest request) {
        return miniOrderService.createOrder(request);
    }

    public List<MiniModels.OrderVO> listOrders(String status) {
        return miniOrderService.listOrders(status);
    }

    public MiniModels.OrderVO updateOrderStatus(MiniModels.OrderStatusUpdateRequest request) {
        return miniOrderService.updateOrderStatus(request.resolvedOrderNo(), request.status());
    }

    public MiniModels.PayPrepareVO unifiedOrder(MiniModels.PayUnifiedOrderRequest request) {
        return miniPaymentService.unifiedOrder(request.resolvedOrderNo());
    }

    public void handlePaymentNotify(MiniModels.PaymentNotifyHeaders headers, String body) {
        miniPaymentService.handlePaymentNotify(headers, body);
    }
}
