package com.codex.pearlshop.mini.controller;

import com.codex.pearlshop.common.api.ApiResponse;
import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.mini.service.MiniShopService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/mini")
public class MiniShopController {

    private static final Logger log = LoggerFactory.getLogger(MiniShopController.class);

    private final MiniShopService miniShopService;

    public MiniShopController(MiniShopService miniShopService) {
        this.miniShopService = miniShopService;
    }

    @PostMapping("/auth/login")
    public ApiResponse<MiniModels.LoginVO> login(@Valid @RequestBody MiniModels.LoginRequest request) {
        return ApiResponse.success("登录成功", miniShopService.login(request));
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

    @PostMapping("/pay/notify")
    public ResponseEntity<?> payNotify(
            @RequestHeader(value = "Wechatpay-Serial", required = false) String serial,
            @RequestHeader(value = "Wechatpay-Nonce", required = false) String nonce,
            @RequestHeader(value = "Wechatpay-Signature", required = false) String signature,
            @RequestHeader(value = "Wechatpay-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "Wechatpay-Signature-Type", required = false) String signType,
            @RequestBody String body
    ) {
        MiniModels.PaymentNotifyHeaders headers = new MiniModels.PaymentNotifyHeaders(
                serial,
                nonce,
                signature,
                timestamp,
                signType
        );
        try {
            miniShopService.handlePaymentNotify(headers, body);
            return ResponseEntity.noContent().build();
        } catch (BusinessException exception) {
            HttpStatus status = resolveNotifyStatus(exception.getCode());
            log.warn("Wechat Pay notify failed with status {}", status.value(), exception);
            return ResponseEntity.status(status)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new NotifyFailureResponse("FAIL", exception.getMessage()));
        } catch (Exception exception) {
            log.error("Unexpected Wechat Pay notify failure", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new NotifyFailureResponse("FAIL", "服务器内部错误"));
        }
    }

    private HttpStatus resolveNotifyStatus(int code) {
        if (code >= 400 && code < 500) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private record NotifyFailureResponse(
            String code,
            String message
    ) {
    }
}
