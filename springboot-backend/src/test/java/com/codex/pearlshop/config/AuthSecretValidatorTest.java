package com.codex.pearlshop.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationRunner;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthSecretValidatorTest {

    @Test
    void skipsValidationInDevProfile() throws Exception {
        AuthSecretValidator validator = new AuthSecretValidator();
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");

        AdminAuthProperties adminAuthProperties = new AdminAuthProperties();
        adminAuthProperties.setTokenSecret("change-me-admin-in-production");
        MiniAuthProperties miniAuthProperties = new MiniAuthProperties();
        miniAuthProperties.setTokenSecret("change-me-in-production");

        ApplicationRunner runner = validator.authSecretValidationRunner(environment, adminAuthProperties, miniAuthProperties);

        assertDoesNotThrow(() -> runner.run(null));
    }

    @Test
    void rejectsDefaultSecretsOutsideDevProfile() {
        AuthSecretValidator validator = new AuthSecretValidator();
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod");

        AdminAuthProperties adminAuthProperties = new AdminAuthProperties();
        adminAuthProperties.setTokenSecret("change-me-admin-in-production");
        MiniAuthProperties miniAuthProperties = new MiniAuthProperties();
        miniAuthProperties.setTokenSecret("change-me-in-production");

        ApplicationRunner runner = validator.authSecretValidationRunner(environment, adminAuthProperties, miniAuthProperties);

        assertThrows(IllegalStateException.class, () -> runner.run(null));
    }
}
