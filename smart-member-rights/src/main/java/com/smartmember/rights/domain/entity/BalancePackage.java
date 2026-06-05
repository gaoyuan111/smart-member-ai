package com.smartmember.rights.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 储值套餐
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_balance_package")
public class BalancePackage extends BaseEntity {

    private String packageName;
    private BigDecimal payAmount;
    private BigDecimal giftAmount;
    private Long giftPoints;
    private Long levelId;
    private Integer sortOrder;
    private Integer status;
}
