package com.codex.pearlshop.mini.auth;

public final class MiniUserContext {

    private static final ThreadLocal<MiniSessionUser> HOLDER = new ThreadLocal<>();

    private MiniUserContext() {
    }

    public static void set(MiniSessionUser user) {
        HOLDER.set(user);
    }

    public static MiniSessionUser get() {
        return HOLDER.get();
    }

    public static Long requireUserId() {
        MiniSessionUser user = HOLDER.get();
        return user == null ? null : user.userId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
