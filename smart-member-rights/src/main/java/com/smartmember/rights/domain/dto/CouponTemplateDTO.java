package com.smartmember.rights.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板参数
 */
@Data
public class CouponTemplateDTO {

    @NotBlank(message = "券名称不能为空")
    private String templateName;

    @NotNull(message = "券类型不能为空")
    private Integer couponType;

    private BigDecimal discountAmount;
    private BigDecimal discountRate;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;

    @NotNull(message = "发行总量不能为空")
    private Integer totalCount;

    private Integer perLimit = 1;
    private Integer useScope = 1;
    private String scopeIds;
    private Integer validType = 1;
    private LocalDateTime validStartTime;
    private LocalDateTime validEndTime;
    private Integer validDays;
    private String receiveLevelIds;
    private String useDescription;
}
