package com.smartmember.rights.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.rights.domain.dto.CouponIssueDTO;
import com.smartmember.rights.domain.dto.CouponTemplateDTO;
import com.smartmember.rights.domain.entity.CouponTemplate;
import com.smartmember.rights.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 优惠券管理接口(管理后台)
 */
@Tag(name = "优惠券管理-后台")
@RestController
@RequestMapping("/api/admin/coupon")
@RequireAdmin
public class AdminCouponController {

    @Resource
    private CouponService couponService;

    @Operation(summary ="创建券模板")
    @PostMapping("/template")
    public R<Void> createTemplate(@Valid @RequestBody CouponTemplateDTO dto) {
        couponService.createTemplate(dto);
        return R.ok();
    }

    @Operation(summary ="编辑券模板")
    @PutMapping("/template/{id}")
    public R<Void> updateTemplate(@PathVariable Long id, @Valid @RequestBody CouponTemplateDTO dto) {
        couponService.updateTemplate(id, dto);
        return R.ok();
    }

    @Operation(summary ="券模板列表")
    @GetMapping("/template/list")
    public R<PageResult<CouponTemplate>> listTemplates(PageQuery query) {
        return R.ok(couponService.listTemplates(query));
    }

    @Operation(summary ="批量发放优惠券")
    @PostMapping("/template/{id}/issue")
    public R<Void> issueCoupon(@PathVariable Long id, @RequestBody CouponIssueDTO dto) {
        couponService.issueCoupon(id, dto);
        return R.ok();
    }
}
