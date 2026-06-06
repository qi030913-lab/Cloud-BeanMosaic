package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.store.MockDataStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MiniShopService {

    private final MockDataStore mockDataStore;

    public MiniShopService(MockDataStore mockDataStore) {
        this.mockDataStore = mockDataStore;
    }

    public List<MiniModels.CategoryVO> listCategories() {
        return mockDataStore.listCategories();
    }

    public List<MiniModels.ProductVO> listProducts(String categoryId, String keyword) {
        return mockDataStore.listMiniProducts(categoryId, keyword);
    }

    public MiniModels.CartListVO getCart() {
        return mockDataStore.getCart();
    }

    public MiniModels.CartListVO addCart(MiniModels.CartAddRequest request) {
        return mockDataStore.addCartItem(request.productId(), request.quantity());
    }

    public MiniModels.CartListVO updateCart(MiniModels.CartUpdateRequest request) {
        return mockDataStore.updateCartItem(request.productId(), request.quantity());
    }

    public MiniModels.AddressVO getDefaultAddress() {
        return mockDataStore.getDefaultAddress();
    }

    public MiniModels.AddressVO saveAddress(MiniModels.AddressSaveRequest request) {
        return mockDataStore.saveDefaultAddress(request);
    }

    public MiniModels.OrderVO createOrder(MiniModels.CreateOrderRequest request) {
        return mockDataStore.createOrder(request);
    }

    public List<MiniModels.OrderVO> listOrders(String status) {
        return mockDataStore.listMiniOrders(status);
    }

    public MiniModels.OrderVO updateOrderStatus(MiniModels.OrderStatusUpdateRequest request) {
        return mockDataStore.updateMiniOrderStatus(request.orderId(), request.status());
    }

    public MiniModels.PayPrepareVO unifiedOrder(MiniModels.PayUnifiedOrderRequest request) {
        return mockDataStore.preparePayment(request.orderId());
    }

    public MiniModels.OrderVO paySuccess(MiniModels.PayUnifiedOrderRequest request) {
        return mockDataStore.mockPaySuccess(request.orderId());
    }
}
