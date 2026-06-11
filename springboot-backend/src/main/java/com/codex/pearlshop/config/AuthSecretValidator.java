package com.codex.pearlshop.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Configuration
public class AuthSecretValidator {

    private static final String DEFAULT_ADMIN_SECRET = "change-me-admin-in-production";
    private static final String DEFAULT_MINI_SECRET = "change-me-in-production";

    @Bean
    public ApplicationRunner authSecretValidationRunner(Environment environment,
                                                        AdminAuthProperties adminAuthProperties,
                                                        MiniAuthProperties miniAuthProperties) {
        return args -> {
            if (isDevelopmentEnvironment(environment)) {
                return;
            }

            validateSecret("admin.auth.token-secret", adminAuthProperties.getTokenSecret(), DEFAULT_ADMIN_SECRET);
            validateSecret("mini.auth.token-secret", miniAuthProperties.getTokenSecret(), DEFAULT_MINI_SECRET);
        };
    }

    private boolean isDevelopmentEnvironment(Environment environment) {
        return Arrays.stream(environment.getActiveProfiles()).anyMatch("dev"::equalsIgnoreCase);
    }

    private void validateSecret(String propertyName, String secret, String defaultValue) {
        if (!StringUtils.hasText(secret) || defaultValue.equals(secret)) {
            throw new IllegalStateException(propertyName + " must be overridden outside the dev profile");
        }
    }
}
