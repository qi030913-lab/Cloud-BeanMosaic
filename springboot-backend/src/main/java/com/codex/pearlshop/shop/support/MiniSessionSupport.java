package com.codex.pearlshop.shop.support;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.mini.auth.MiniSessionUser;
import com.codex.pearlshop.mini.auth.MiniUserContext;
import org.springframework.stereotype.Component;

@Component
public class MiniSessionSupport {

    public MiniSessionUser requireCurrentUser() {
        MiniSessionUser user = MiniUserContext.get();
        if (user == null || user.userId() == null) {
            throw new BusinessException(401, "未登录");
        }
        return user;
    }

    public Long currentUserId() {
        return requireCurrentUser().userId();
    }
}
