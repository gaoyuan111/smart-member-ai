package com.smartmember.rights.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 优惠券使用结果
 */
@Data
public class CouponUseVO {

    private Long couponId;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
}
