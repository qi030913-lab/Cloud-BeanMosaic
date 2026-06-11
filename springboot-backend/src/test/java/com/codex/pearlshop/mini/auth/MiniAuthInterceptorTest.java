package com.codex.pearlshop.mini.auth;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

class MiniAuthInterceptorTest {

    @Test
    void allowsAnonymousProductDetailRequests() {
        MiniAuthInterceptor interceptor = new MiniAuthInterceptor(mock(MiniAuthTokenService.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/mini/product/detail");

        assertDoesNotThrow(() -> interceptor.preHandle(request, null, new Object()));
    }
}
