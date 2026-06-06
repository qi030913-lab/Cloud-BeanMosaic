package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.store.MockDataStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final MockDataStore mockDataStore;

    public AdminService(MockDataStore mockDataStore) {
        this.mockDataStore = mockDataStore;
    }

    public AdminModels.LoginVO login(AdminModels.LoginRequest request) {
        return mockDataStore.login(request.username(), request.password());
    }

    public List<AdminModels.SummaryCardVO> summary() {
        return mockDataStore.listSummaryCards();
    }

    public AdminModels.DashboardOrderTrendVO orderTrend() {
        return mockDataStore.getDashboardOrderTrend();
    }

    public AdminModels.DashboardSalesTrendVO salesTrend() {
        return mockDataStore.getDashboardSalesTrend();
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return mockDataStore.listSourceDistribution();
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return mockDataStore.listCategoryRanking();
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return mockDataStore.listInventoryWarning();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return mockDataStore.listFulfillmentFunnel();
    }

    public List<AdminModels.TodoItemVO> todoList() {
        return mockDataStore.listTodoItems();
    }

    public PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        return mockDataStore.pageProducts(pageNum, pageSize, keyword, category, status);
    }

    public AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        return mockDataStore.saveProduct(request);
    }

    public AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        return mockDataStore.updateProductStatus(request);
    }

    public AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        return mockDataStore.updateProductStock(request);
    }

    public PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        return mockDataStore.pageOrders(pageNum, pageSize, keyword, payStatus, orderStatus);
    }

    public AdminModels.OrderStatusTrendVO orderStatusTrend() {
        return mockDataStore.getOrderStatusTrend();
    }

    public AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        return mockDataStore.deliverOrder(request);
    }

    public PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        return mockDataStore.pageUsers(pageNum, pageSize, keyword);
    }
}
