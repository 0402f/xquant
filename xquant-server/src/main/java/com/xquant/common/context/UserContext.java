package com.xquant.common.context;

import com.xquant.common.exception.BizException;

public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "请先登录");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
