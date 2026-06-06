package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import com.codex.pearlshop.persistence.service.DatabaseShopService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final DatabaseShopService databaseShopService;

    public AdminService(DatabaseShopService databaseShopService) {
        this.databaseShopService = databaseShopService;
    }

    public AdminModels.LoginVO login(AdminModels.LoginRequest request) {
        return databaseShopService.adminLogin(request);
    }

    public List<AdminModels.SummaryCardVO> summary() {
        return databaseShopService.dashboardSummary();
    }

    public AdminModels.DashboardOrderTrendVO orderTrend() {
        return databaseShopService.dashboardOrderTrend();
    }

    public AdminModels.DashboardSalesTrendVO salesTrend() {
        return databaseShopService.dashboardSalesTrend();
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return databaseShopService.sourceDistribution();
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return databaseShopService.categoryRanking();
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return databaseShopService.inventoryWarning();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return databaseShopService.fulfillmentFunnel();
    }

    public List<AdminModels.TodoItemVO> todoList() {
        return databaseShopService.todoList();
    }

    public PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        return databaseShopService.pageProducts(pageNum, pageSize, keyword, category, status);
    }

    public AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        return databaseShopService.saveProduct(request);
    }

    public AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        return databaseShopService.updateProductStatus(request);
    }

    public AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        return databaseShopService.updateProductStock(request);
    }

    public PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        return databaseShopService.pageOrders(pageNum, pageSize, keyword, payStatus, orderStatus);
    }

    public AdminModels.OrderStatusTrendVO orderStatusTrend() {
        return databaseShopService.orderTrend();
    }

    public AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        return databaseShopService.deliverOrder(request);
    }

    public PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        return databaseShopService.pageUsers(pageNum, pageSize, keyword);
    }
}
