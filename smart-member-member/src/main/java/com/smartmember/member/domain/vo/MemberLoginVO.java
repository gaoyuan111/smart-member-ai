package com.smartmember.member.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员登录响应
 */
@Data
public class MemberLoginVO {

    private Long memberId;
    private String memberNo;
    private String nickname;
    private String avatar;
    private String levelName;
    private Long points;
    private BigDecimal balance;
    private String token;
    private String refreshToken;
}
