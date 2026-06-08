package com.codex.pearlshop.admin.auth;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.config.AdminAuthProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class AdminAuthTokenService {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private final AdminAuthProperties properties;

    public AdminAuthTokenService(AdminAuthProperties properties) {
        this.properties = properties;
    }

    public String generateToken(Long adminId, String username, String roleCode) {
        long expiresAt = Instant.now().getEpochSecond() + properties.getTokenExpireSeconds();
        String payload = adminId + ":" + username + ":" + roleCode + ":" + expiresAt;
        String signature = sign(payload);
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((payload + "." + signature).getBytes(StandardCharsets.UTF_8));
    }

    public AdminSessionUser parseToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "未登录");
        }

        String decoded;
        try {
            decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(401, "登录状态无效");
        }

        int dotIndex = decoded.lastIndexOf('.');
        if (dotIndex < 0) {
            throw new BusinessException(401, "登录状态无效");
        }

        String payload = decoded.substring(0, dotIndex);
        String signature = decoded.substring(dotIndex + 1);
        if (!sign(payload).equals(signature)) {
            throw new BusinessException(401, "登录状态无效");
        }

        String[] parts = payload.split(":", 4);
        if (parts.length != 4) {
            throw new BusinessException(401, "登录状态无效");
        }

        long expiresAt;
        try {
            expiresAt = Long.parseLong(parts[3]);
        } catch (NumberFormatException exception) {
            throw new BusinessException(401, "登录状态无效");
        }
        if (Instant.now().getEpochSecond() > expiresAt) {
            throw new BusinessException(401, "登录已过期");
        }

        try {
            return new AdminSessionUser(Long.parseLong(parts[0]), parts[1], parts[2]);
        } catch (NumberFormatException exception) {
            throw new BusinessException(401, "登录状态无效");
        }
    }

    private String sign(String payload) {
        if (!StringUtils.hasText(properties.getTokenSecret())) {
            throw new IllegalStateException("admin.auth.token-secret must not be empty");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(properties.getTokenSecret().getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to sign admin auth token", exception);
        }
    }
}
