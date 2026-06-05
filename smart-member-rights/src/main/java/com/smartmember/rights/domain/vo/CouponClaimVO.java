package com.smartmember.rights.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 领券结果
 */
@Data
public class CouponClaimVO {

    private Long couponId;
    private String couponCode;
    private String templateName;
    private BigDecimal discountAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
}
