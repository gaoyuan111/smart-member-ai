package com.smartmember.rights.service;

import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.rights.domain.dto.CouponIssueDTO;
import com.smartmember.rights.domain.dto.CouponTemplateDTO;
import com.smartmember.rights.domain.dto.CouponUseDTO;
import com.smartmember.rights.domain.entity.CouponTemplate;
import com.smartmember.rights.domain.entity.MemberCoupon;
import com.smartmember.rights.domain.vo.CouponClaimVO;
import com.smartmember.rights.domain.vo.CouponUseVO;

import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService {

    /** 创建券模板 */
    void createTemplate(CouponTemplateDTO dto);

    /** 编辑券模板 */
    void updateTemplate(Long id, CouponTemplateDTO dto);

    /** 券模板列表 */
    PageResult<CouponTemplate> listTemplates(PageQuery query);

    /** 批量发放优惠券 */
    void issueCoupon(Long templateId, CouponIssueDTO dto);

    /** 会员可领取的优惠券 */
    List<CouponTemplate> getAvailableCoupons();

    /** 领取优惠券 */
    CouponClaimVO claimCoupon(Long templateId);

    /** 我的优惠券 */
    PageResult<MemberCoupon> getMyCoupons(Integer status, PageQuery query);

    /** 使用优惠券(核销) */
    CouponUseVO useCoupon(CouponUseDTO dto);
}
