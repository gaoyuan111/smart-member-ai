package com.smartmember.common.security.utils;

import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.result.ResultCode;

/**
 * 安全工具类(获取当前登录用户)
 */
public final class SecurityUtils {

    private static final ThreadLocal<LoginUser> LOGIN_USER = new ThreadLocal<>();

    private SecurityUtils() {}

    public static void setLoginUser(LoginUser loginUser) {
        LOGIN_USER.set(loginUser);
    }

    public static LoginUser getLoginUser() {
        LoginUser user = LOGIN_USER.get();
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }

    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    public static String getUsername() {
        return getLoginUser().getUsername();
    }

    public static String getUserType() {
        return getLoginUser().getUserType();
    }

    public static boolean isMember() {
        return "member".equals(getUserType());
    }

    public static boolean isAdmin() {
        return "admin".equals(getUserType());
    }

    public static void clear() {
        LOGIN_USER.remove();
    }
}
