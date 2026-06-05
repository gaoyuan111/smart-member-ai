package com.smartmember.common.security.utils;

import lombok.Data;

import java.io.Serializable;

/**
 * 当前登录用户信息
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 用户类型: member/admin */
    private String userType;

    public LoginUser() {}

    public LoginUser(Long userId, String username, String userType) {
        this.userId = userId;
        this.username = username;
        this.userType = userType;
    }
}
