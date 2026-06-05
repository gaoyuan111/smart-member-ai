package com.smartmember.rights.domain.dto;

import lombok.Data;

import java.util.List;

/**
 * 优惠券发放参数
 */
@Data
 public class CouponIssueDTO {

    /** 指定会员ID列表 */
    private List<Long> memberIds;

    /** 按等级发放 */
    private Long levelId;

    /** 按标签发放 */
    private List<Long> tagIds;
}
