package com.codex.pearlshop.admin.auth;

import com.codex.pearlshop.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final AdminAuthTokenService adminAuthTokenService;

    public AdminAuthInterceptor(AdminAuthTokenService adminAuthTokenService) {
        this.adminAuthTokenService = adminAuthTokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if (isAnonymousPath(path)) {
            return true;
        }

        String authorization = request.getHeader(AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            throw new BusinessException(401, "未登录");
        }

        AdminUserContext.set(adminAuthTokenService.parseToken(authorization.substring(BEARER_PREFIX.length())));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AdminUserContext.clear();
    }

    private boolean isAnonymousPath(String path) {
        List<String> patterns = List.of(
                "/api/admin/auth/login"
        );
        return patterns.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
