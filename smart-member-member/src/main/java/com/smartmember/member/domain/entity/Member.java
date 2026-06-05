package com.smartmember.member.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member")
public class Member extends BaseEntity {

    private String memberNo;
    private String nickname;
    private String avatar;
    private String phone;
    private String phoneHash;
    private String password;
    private String realName;
    private String idCard;
    private Integer gender;
    private LocalDate birthday;
    private String email;
    private Integer status;
    private Long levelId;
    private Long points;
    private Long totalPoints;
    private BigDecimal totalConsume;
    private BigDecimal monthConsume;
    private BigDecimal balance;
    private Integer registerSource;
    private LocalDateTime registerTime;
    private LocalDateTime lastLoginTime;
    private String lastLoginIp;
    private String remark;
}
