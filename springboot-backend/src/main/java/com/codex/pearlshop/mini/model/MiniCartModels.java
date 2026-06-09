package com.codex.pearlshop.mini.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class MiniCartModels {

    private MiniCartModels() {
    }

    public record CartItemVO(
            String id,
            String categoryId,
            String categoryName,
            String name,
            String desc,
            String price,
            int stock,
            int sales,
            String tag,
            int quantity
    ) {
    }

    public record CartSummaryVO(
            int count,
            String amount
    ) {
    }

    public record CartListVO(
            List<CartItemVO> items,
            CartSummaryVO summary
    ) {
    }

    public record CartAddRequest(
            @NotBlank(message = "商品ID不能为空") String productId,
            @NotNull(message = "数量不能为空")
            @Min(value = 1, message = "数量必须大于0") Integer quantity
    ) {
    }

    public record CartUpdateRequest(
            @NotBlank(message = "商品ID不能为空") String productId,
            @NotNull(message = "数量不能为空")
            @Min(value = 0, message = "数量不能小于0") Integer quantity
    ) {
    }
}
