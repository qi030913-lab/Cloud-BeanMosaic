package com.codex.pearlshop.admin.service;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.common.api.PageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AdminAuthService adminAuthService;
    private final AdminDashboardService adminDashboardService;
    private final AdminProductService adminProductService;
    private final AdminOrderService adminOrderService;
    private final AdminUserService adminUserService;

    public AdminService(AdminAuthService adminAuthService,
                        AdminDashboardService adminDashboardService,
                        AdminProductService adminProductService,
                        AdminOrderService adminOrderService,
                        AdminUserService adminUserService) {
        this.adminAuthService = adminAuthService;
        this.adminDashboardService = adminDashboardService;
        this.adminProductService = adminProductService;
        this.adminOrderService = adminOrderService;
        this.adminUserService = adminUserService;
    }

    public AdminModels.LoginVO login(AdminModels.LoginRequest request) {
        return adminAuthService.login(request);
    }

    public List<AdminModels.SummaryCardVO> summary() {
        return adminDashboardService.summary();
    }

    public AdminModels.DashboardOrderTrendVO orderTrend() {
        return adminDashboardService.orderTrend();
    }

    public AdminModels.DashboardSalesTrendVO salesTrend() {
        return adminDashboardService.salesTrend();
    }

    public List<AdminModels.NamedValueVO> sourceDistribution() {
        return adminDashboardService.sourceDistribution();
    }

    public List<AdminModels.NamedValueVO> categoryRanking() {
        return adminDashboardService.categoryRanking();
    }

    public List<AdminModels.NamedValueVO> inventoryWarning() {
        return adminDashboardService.inventoryWarning();
    }

    public List<AdminModels.NamedValueVO> fulfillmentFunnel() {
        return adminDashboardService.fulfillmentFunnel();
    }

    public List<AdminModels.TodoItemVO> todoList() {
        return adminDashboardService.todoList();
    }

    public List<AdminModels.CategoryVO> listCategories() {
        return adminProductService.listCategories();
    }

    public PageResponse<AdminModels.ProductPageItemVO> pageProducts(int pageNum, int pageSize, String keyword, String category, String status) {
        return adminProductService.pageProducts(pageNum, pageSize, keyword, category, status);
    }

    public AdminModels.ProductPageItemVO saveProduct(AdminModels.ProductSaveRequest request) {
        return adminProductService.saveProduct(request);
    }

    public AdminModels.ProductPageItemVO updateProductStatus(AdminModels.ProductStatusUpdateRequest request) {
        return adminProductService.updateProductStatus(request);
    }

    public AdminModels.ProductPageItemVO updateProductStock(AdminModels.ProductStockUpdateRequest request) {
        return adminProductService.updateProductStock(request);
    }

    public PageResponse<AdminModels.OrderPageItemVO> pageOrders(int pageNum, int pageSize, String keyword, String payStatus, String orderStatus) {
        return adminOrderService.pageOrders(pageNum, pageSize, keyword, payStatus, orderStatus);
    }

    public AdminModels.OrderStatusTrendVO orderStatusTrend() {
        return adminOrderService.orderTrend();
    }

    public AdminModels.OrderPageItemVO deliverOrder(AdminModels.OrderDeliverRequest request) {
        return adminOrderService.deliverOrder(request);
    }

    public PageResponse<AdminModels.UserPageItemVO> pageUsers(int pageNum, int pageSize, String keyword) {
        return adminUserService.pageUsers(pageNum, pageSize, keyword);
    }
}
