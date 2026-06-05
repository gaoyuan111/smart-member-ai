package com.smartmember.rights.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 积分规则
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_points_rule")
public class PointsRule extends BaseEntity {

    private String ruleName;
    private String ruleCode;
    private Integer ruleType;
    private Long pointsValue;
    private BigDecimal pointsRate;
    private Long maxPoints;
    private Long dailyLimit;
    private Integer expireDays;
    private Integer status;
}
