package com.smartmember.member.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会员等级实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_level")
public class MemberLevel extends BaseEntity {

    private String levelName;
    private String levelCode;
    private String levelIcon;
    private Integer levelSort;
    private BigDecimal upgradeAmount;
    private Long upgradePoints;
    private BigDecimal discountRate;
    private BigDecimal pointsRate;
    private BigDecimal monthProtectAmount;
    private Long birthdayBonusPoints;
    private Integer freeShipping;
    private Integer priorityService;
    private Integer status;
    private String remark;
}
