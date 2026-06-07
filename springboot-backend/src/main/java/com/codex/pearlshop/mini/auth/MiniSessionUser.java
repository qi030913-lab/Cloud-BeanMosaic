package com.codex.pearlshop.mini.auth;

public record MiniSessionUser(
        Long userId,
        String openId
) {
}
