package com.codex.pearlshop.mini.model;

import jakarta.validation.constraints.NotBlank;

public final class MiniAddressModels {

    private MiniAddressModels() {
    }

    public record AddressVO(
            Long id,
            String receiverName,
            String receiverPhone,
            String province,
            String city,
            String district,
            String detailAddress,
            Boolean isDefault
    ) {
    }

    public record AddressSaveRequest(
            @NotBlank(message = "收件人不能为空") String receiverName,
            @NotBlank(message = "手机号不能为空") String receiverPhone,
            @NotBlank(message = "省份不能为空") String province,
            @NotBlank(message = "城市不能为空") String city,
            @NotBlank(message = "区县不能为空") String district,
            @NotBlank(message = "详细地址不能为空") String detailAddress
    ) {
    }
}
