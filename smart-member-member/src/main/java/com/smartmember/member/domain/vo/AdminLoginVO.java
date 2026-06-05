package com.smartmember.member.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 管理员登录响应
 */
@Data
public class AdminLoginVO {

    private Long adminId;
    private String username;
    private String realName;
    private List<String> permissions;
    private String token;
}
