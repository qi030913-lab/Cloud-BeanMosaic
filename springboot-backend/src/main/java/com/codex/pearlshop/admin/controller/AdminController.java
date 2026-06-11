package com.codex.pearlshop.admin.controller;

import com.codex.pearlshop.admin.model.AdminModels;
import com.codex.pearlshop.admin.service.AdminService;
import com.codex.pearlshop.common.api.ApiResponse;
import com.codex.pearlshop.common.api.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/auth/login")
    public ApiResponse<AdminModels.LoginVO> login(@Valid @RequestBody AdminModels.LoginRequest request) {
        return ApiResponse.success("登录成功", adminService.login(request));
    }

    @GetMapping("/dashboard/summary")
    public ApiResponse<List<AdminModels.SummaryCardVO>> dashboardSummary() {
        return ApiResponse.success(adminService.summary());
    }

    @GetMapping("/dashboard/order-trend")
    public ApiResponse<AdminModels.DashboardOrderTrendVO> dashboardOrderTrend() {
        return ApiResponse.success(adminService.orderTrend());
    }

    @GetMapping("/dashboard/sales-trend")
    public ApiResponse<AdminModels.DashboardSalesTrendVO> dashboardSalesTrend() {
        return ApiResponse.success(adminService.salesTrend());
    }

    @GetMapping("/dashboard/source-distribution")
    public ApiResponse<List<AdminModels.NamedValueVO>> sourceDistribution() {
        return ApiResponse.success(adminService.sourceDistribution());
    }

    @GetMapping("/dashboard/category-ranking")
    public ApiResponse<List<AdminModels.NamedValueVO>> categoryRanking() {
        return ApiResponse.success(adminService.categoryRanking());
    }

    @GetMapping("/dashboard/inventory-warning")
    public ApiResponse<List<AdminModels.NamedValueVO>> inventoryWarning() {
        return ApiResponse.success(adminService.inventoryWarning());
    }

    @GetMapping("/dashboard/fulfillment-funnel")
    public ApiResponse<List<AdminModels.NamedValueVO>> fulfillmentFunnel() {
        return ApiResponse.success(adminService.fulfillmentFunnel());
    }

    @GetMapping("/dashboard/todo-list")
    public ApiResponse<List<AdminModels.TodoItemVO>> todoList() {
        return ApiResponse.success(adminService.todoList());
    }

    @GetMapping("/category/list")
    public ApiResponse<List<AdminModels.CategoryVO>> listCategories() {
        return ApiResponse.success(adminService.listCategories());
    }

    @GetMapping("/product/page")
    public ApiResponse<PageResponse<AdminModels.ProductPageItemVO>> pageProducts(
            @RequestParam(defaultValue = "1") @Min(1) int pageNum,
            @RequestParam(defaultValue = "10") @Min(1) int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(adminService.pageProducts(pageNum, pageSize, keyword, category, status));
    }

    @PostMapping("/product/save")
    public ApiResponse<AdminModels.ProductPageItemVO> saveProduct(@Valid @RequestBody AdminModels.ProductSaveRequest request) {
        return ApiResponse.success("商品已保存", adminService.saveProduct(request));
    }

    @PostMapping("/product/status")
    public ApiResponse<AdminModels.ProductPageItemVO> updateProductStatus(@Valid @RequestBody AdminModels.ProductStatusUpdateRequest request) {
        return ApiResponse.success("商品状态已更新", adminService.updateProductStatus(request));
    }

    @PostMapping("/product/stock/update")
    public ApiResponse<AdminModels.ProductPageItemVO> updateProductStock(@Valid @RequestBody AdminModels.ProductStockUpdateRequest request) {
        return ApiResponse.success("库存已更新", adminService.updateProductStock(request));
    }

    @GetMapping("/order/page")
    public ApiResponse<PageResponse<AdminModels.OrderPageItemVO>> pageOrders(
            @RequestParam(defaultValue = "1") @Min(1) int pageNum,
            @RequestParam(defaultValue = "10") @Min(1) int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String payStatus,
            @RequestParam(required = false) String orderStatus
    ) {
        return ApiResponse.success(adminService.pageOrders(pageNum, pageSize, keyword, payStatus, orderStatus));
    }

    @GetMapping("/order/trend")
    public ApiResponse<AdminModels.OrderStatusTrendVO> orderTrend() {
        return ApiResponse.success(adminService.orderStatusTrend());
    }

    @PostMapping("/order/deliver")
    public ApiResponse<AdminModels.OrderPageItemVO> deliverOrder(@Valid @RequestBody AdminModels.OrderDeliverRequest request) {
        return ApiResponse.success("发货成功", adminService.deliverOrder(request));
    }

    @GetMapping("/user/page")
    public ApiResponse<PageResponse<AdminModels.UserPageItemVO>> pageUsers(
            @RequestParam(defaultValue = "1") @Min(1) int pageNum,
            @RequestParam(defaultValue = "10") @Min(1) int pageSize,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(adminService.pageUsers(pageNum, pageSize, keyword));
    }
}
