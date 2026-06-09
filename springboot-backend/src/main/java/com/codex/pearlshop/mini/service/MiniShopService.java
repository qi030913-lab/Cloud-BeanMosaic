package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.persistence.service.DatabaseShopService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MiniShopService {

    private final DatabaseShopService databaseShopService;

    public MiniShopService(DatabaseShopService databaseShopService) {
        this.databaseShopService = databaseShopService;
    }

    public MiniModels.LoginVO login(MiniModels.LoginRequest request) {
        return databaseShopService.miniLogin(request.code());
    }

    public List<MiniModels.CategoryVO> listCategories() {
        return databaseShopService.listCategories();
    }

    public List<MiniModels.ProductVO> listProducts(String categoryId, String keyword) {
        return databaseShopService.listMiniProducts(categoryId, keyword);
    }

    public MiniModels.CartListVO getCart() {
        return databaseShopService.getCart();
    }

    public MiniModels.CartListVO addCart(MiniModels.CartAddRequest request) {
        return databaseShopService.addCartItem(request.productId(), request.quantity());
    }

    public MiniModels.CartListVO updateCart(MiniModels.CartUpdateRequest request) {
        return databaseShopService.updateCartItem(request.productId(), request.quantity());
    }

    public MiniModels.AddressVO getDefaultAddress() {
        return databaseShopService.getDefaultAddress();
    }

    public MiniModels.AddressVO saveAddress(MiniModels.AddressSaveRequest request) {
        return databaseShopService.saveDefaultAddress(request);
    }

    public MiniModels.OrderVO createOrder(MiniModels.CreateOrderRequest request) {
        return databaseShopService.createOrder(request);
    }

    public List<MiniModels.OrderVO> listOrders(String status) {
        return databaseShopService.listMiniOrders(status);
    }

    public MiniModels.OrderVO updateOrderStatus(MiniModels.OrderStatusUpdateRequest request) {
        return databaseShopService.updateMiniOrderStatus(request.resolvedOrderNo(), request.status());
    }

    public MiniModels.PayPrepareVO unifiedOrder(MiniModels.PayUnifiedOrderRequest request) {
        return databaseShopService.unifiedOrder(request.resolvedOrderNo());
    }

    public void handlePaymentNotify(MiniModels.PaymentNotifyHeaders headers, String body) {
        databaseShopService.handlePaymentNotify(headers, body);
    }
}
