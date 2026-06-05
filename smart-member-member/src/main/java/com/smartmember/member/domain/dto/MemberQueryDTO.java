package com.smartmember.member.domain.dto;

import com.smartmember.common.core.page.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * 会员查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MemberQueryDTO extends PageQuery {

    /** 关键词(手机号/昵称/会员编号) */
    private String keyword;

    /** 等级ID */
    private Long levelId;

    /** 状态 */
    private Integer status;

    /** 标签ID列表 */
    private List<Long> tagIds;

    /** 注册开始时间 */
    private LocalDate startTime;

    /** 注册结束时间 */
    private LocalDate endTime;
}
