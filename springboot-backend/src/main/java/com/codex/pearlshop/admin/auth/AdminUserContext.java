package com.codex.pearlshop.admin.auth;

public final class AdminUserContext {

    private static final ThreadLocal<AdminSessionUser> HOLDER = new ThreadLocal<>();

    private AdminUserContext() {
    }

    public static void set(AdminSessionUser user) {
        HOLDER.set(user);
    }

    public static AdminSessionUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
