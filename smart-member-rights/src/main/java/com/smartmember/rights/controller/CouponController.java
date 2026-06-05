package com.smartmember.rights.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.rights.domain.dto.CouponUseDTO;
import com.smartmember.rights.domain.entity.CouponTemplate;
import com.smartmember.rights.domain.entity.MemberCoupon;
import com.smartmember.rights.domain.vo.CouponClaimVO;
import com.smartmember.rights.domain.vo.CouponUseVO;
import com.smartmember.rights.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 优惠券接口(会员端)
 */
@Tag(name = "优惠券")
@RestController
@RequestMapping("/api/member/coupon")
@RequireMember
public class CouponController {

    @Resource
    private CouponService couponService;

    @Operation(summary ="可领取的优惠券")
    @GetMapping("/available")
    public R<List<CouponTemplate>> getAvailable() {
        return R.ok(couponService.getAvailableCoupons());
    }

    @Operation(summary ="领取优惠券")
    @PostMapping("/claim/{templateId}")
    public R<CouponClaimVO> claim(@PathVariable Long templateId) {
        return R.ok(couponService.claimCoupon(templateId));
    }

    @Operation(summary ="我的优惠券")
    @GetMapping("/my")
    public R<PageResult<MemberCoupon>> getMyCoupons(
            @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(couponService.getMyCoupons(status, query));
    }

    @Operation(summary ="使用优惠券")
    @PostMapping("/use")
    public R<CouponUseVO> useCoupon(@Valid @RequestBody CouponUseDTO dto) {
        return R.ok(couponService.useCoupon(dto));
    }
}
