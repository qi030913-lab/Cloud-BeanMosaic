package com.codex.pearlshop.config;

import com.codex.pearlshop.admin.auth.AdminAuthInterceptor;
import com.codex.pearlshop.mini.auth.MiniAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final MiniAuthInterceptor miniAuthInterceptor;

    public WebMvcConfig(AdminAuthInterceptor adminAuthInterceptor,
                        MiniAuthInterceptor miniAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.miniAuthInterceptor = miniAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**");
        registry.addInterceptor(miniAuthInterceptor)
                .addPathPatterns("/api/mini/**");
    }
}
