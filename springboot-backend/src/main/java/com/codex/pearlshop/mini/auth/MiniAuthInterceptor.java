package com.codex.pearlshop.mini.auth;

import com.codex.pearlshop.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class MiniAuthInterceptor implements HandlerInterceptor {

    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final MiniAuthTokenService miniAuthTokenService;

    public MiniAuthInterceptor(MiniAuthTokenService miniAuthTokenService) {
        this.miniAuthTokenService = miniAuthTokenService;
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

        MiniSessionUser sessionUser = miniAuthTokenService.parseToken(authorization.substring(BEARER_PREFIX.length()));
        MiniUserContext.set(sessionUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        MiniUserContext.clear();
    }

    private boolean isAnonymousPath(String path) {
        List<String> patterns = List.of(
                "/api/mini/auth/login",
                "/api/mini/category/list",
                "/api/mini/product/list",
                "/api/mini/product/detail",
                "/api/mini/pay/notify"
        );
        return patterns.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
