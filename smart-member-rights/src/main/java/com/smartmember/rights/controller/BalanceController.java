package com.smartmember.rights.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.rights.domain.entity.BalancePackage;
import com.smartmember.rights.domain.entity.BalanceRecord;
import com.smartmember.rights.service.BalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 储值接口(会员端)
 */
@Tag(name = "储值管理")
@RestController
@RequestMapping("/api/member/balance")
@RequireMember
public class BalanceController {

    @Resource
    private BalanceService balanceService;

    @Operation(summary ="充值套餐列表")
    @GetMapping("/packages")
    public R<List<BalancePackage>> listPackages() {
        return R.ok(balanceService.listPackages());
    }

    @Operation(summary ="我的储值流水")
    @GetMapping("/records")
    public R<PageResult<BalanceRecord>> getRecords(PageQuery query) {
        return R.ok(balanceService.getRecords(query, null));
    }
}

/**
 * 储值管理接口(管理后台)
 */
@Tag(name = "储值管理-后台")
@RestController
@RequestMapping("/api/admin/balance")
@RequireAdmin
class AdminBalanceController {

    @Resource
    private BalanceService balanceService;

    @Operation(summary ="套餐列表")
    @GetMapping("/packages")
    public R<List<BalancePackage>> listPackages() {
        return R.ok(balanceService.listPackages());
    }

    @Operation(summary ="创建套餐")
    @PostMapping("/packages")
    public R<Void> createPackage(@RequestBody BalancePackage pkg) {
        balanceService.createPackage(pkg);
        return R.ok();
    }

    @Operation(summary ="更新套餐")
    @PutMapping("/packages/{id}")
    public R<Void> updatePackage(@PathVariable Long id, @RequestBody BalancePackage pkg) {
        pkg.setId(id);
        balanceService.updatePackage(pkg);
        return R.ok();
    }

    @Operation(summary ="储值流水")
    @GetMapping("/records")
    public R<PageResult<BalanceRecord>> getRecords(PageQuery query,
                                                    @RequestParam(required = false) Long memberId) {
        return R.ok(balanceService.getRecords(query, memberId));
    }
}
