package com.codex.pearlshop.mini.controller;

import com.codex.pearlshop.common.api.ApiResponse;
import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.mini.service.MiniShopService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/mini")
public class MiniShopController {

    private final MiniShopService miniShopService;

    public MiniShopController(MiniShopService miniShopService) {
        this.miniShopService = miniShopService;
    }

    @GetMapping("/category/list")
    public ApiResponse<List<MiniModels.CategoryVO>> listCategories() {
        return ApiResponse.success(miniShopService.listCategories());
    }

    @GetMapping("/product/list")
    public ApiResponse<List<MiniModels.ProductVO>> listProducts(
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(miniShopService.listProducts(categoryId, keyword));
    }

    @GetMapping("/cart/list")
    public ApiResponse<MiniModels.CartListVO> cartList() {
        return ApiResponse.success(miniShopService.getCart());
    }

    @PostMapping("/cart/add")
    public ApiResponse<MiniModels.CartListVO> addCart(@Valid @RequestBody MiniModels.CartAddRequest request) {
        return ApiResponse.success("已加入购物车", miniShopService.addCart(request));
    }

    @PostMapping("/cart/update")
    public ApiResponse<MiniModels.CartListVO> updateCart(@Valid @RequestBody MiniModels.CartUpdateRequest request) {
        return ApiResponse.success("购物车已更新", miniShopService.updateCart(request));
    }

    @GetMapping("/address/default")
    public ApiResponse<MiniModels.AddressVO> defaultAddress() {
        return ApiResponse.success(miniShopService.getDefaultAddress());
    }

    @PostMapping("/address/save")
    public ApiResponse<MiniModels.AddressVO> saveAddress(@Valid @RequestBody MiniModels.AddressSaveRequest request) {
        return ApiResponse.success("地址已保存", miniShopService.saveAddress(request));
    }

    @PostMapping("/order/create")
    public ApiResponse<MiniModels.OrderVO> createOrder(@Valid @RequestBody MiniModels.CreateOrderRequest request) {
        return ApiResponse.success("订单已创建", miniShopService.createOrder(request));
    }

    @GetMapping("/order/list")
    public ApiResponse<List<MiniModels.OrderVO>> listOrders(@RequestParam(required = false) String status) {
        return ApiResponse.success(miniShopService.listOrders(status));
    }

    @PostMapping("/order/status")
    public ApiResponse<MiniModels.OrderVO> updateOrderStatus(@Valid @RequestBody MiniModels.OrderStatusUpdateRequest request) {
        return ApiResponse.success("订单状态已更新", miniShopService.updateOrderStatus(request));
    }

    @PostMapping("/pay/unifiedOrder")
    public ApiResponse<MiniModels.PayPrepareVO> unifiedOrder(@Valid @RequestBody MiniModels.PayUnifiedOrderRequest request) {
        return ApiResponse.success("统一下单成功", miniShopService.unifiedOrder(request));
    }

    @PostMapping("/pay/mock-success")
    public ApiResponse<MiniModels.OrderVO> mockPaySuccess(@Valid @RequestBody MiniModels.PayUnifiedOrderRequest request) {
        return ApiResponse.success("支付成功", miniShopService.paySuccess(request));
    }
}
