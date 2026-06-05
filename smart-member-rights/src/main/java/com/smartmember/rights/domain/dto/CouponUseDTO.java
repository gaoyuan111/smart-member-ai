package com.smartmember.rights.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 优惠券使用参数
 */
@Data
public class CouponUseDTO {

    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;

    @NotNull(message = "订单金额不能为空")
    private BigDecimal orderAmount;
}
