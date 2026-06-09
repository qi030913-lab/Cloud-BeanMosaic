package com.codex.pearlshop.mini.model;

import jakarta.validation.constraints.NotBlank;

public final class MiniAuthModels {

    private MiniAuthModels() {
    }

    public record LoginRequest(
            @NotBlank(message = "code不能为空") String code
    ) {
    }

    public record LoginVO(
            Long userId,
            String openId,
            String token,
            String nickname
    ) {
    }
}
