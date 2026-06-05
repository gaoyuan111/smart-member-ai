package com.smartmember.rights.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 积分调整参数
 */
@Data
public class PointsAdjustDTO {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotNull(message = "积分数量不能为空")
    @Min(value = 1, message = "积分数量必须大于0")
    private Long points;

    /** 调整类型 1-增加 2-扣减 */
    @NotNull(message = "调整类型不能为空")
    private Integer adjustType;

    private String reason;
}
