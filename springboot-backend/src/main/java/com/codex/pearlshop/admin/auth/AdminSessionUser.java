package com.codex.pearlshop.admin.auth;

public record AdminSessionUser(
        Long adminId,
        String username,
        String roleCode
) {
}
