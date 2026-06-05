package com.smartmember.member.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 会员信息更新参数
 */
@Data
public class MemberUpdateDTO {

    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String email;
}
