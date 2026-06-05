package com.smartmember.member.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 会员登录参数
 */
@Data
public class MemberLoginDTO {

    @NotBlank(message = "手机号不能为空")
    private String phone;

    /** 密码(密码登录时必填) */
    private String password;

    /** 验证码(验证码登录时必填) */
    private String smsCode;

    /** 登录方式 1-密码 2-验证码 */
    private Integer loginType;
}
