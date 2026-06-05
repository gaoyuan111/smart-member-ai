package com.smartmember.rights.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.rights.domain.entity.PointsRecord;
import com.smartmember.rights.domain.vo.PointsBalanceVO;
import com.smartmember.rights.domain.vo.SignInVO;
import com.smartmember.rights.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 积分接口(会员端)
 */
@Tag(name = "积分管理")
@RestController
@RequestMapping("/api/member/points")
@RequireMember
public class PointsController {

    @Resource
    private PointsService pointsService;

    @Operation(summary ="积分余额")
    @GetMapping("/balance")
    public R<PointsBalanceVO> getBalance() {
        return R.ok(pointsService.getBalance());
    }

    @Operation(summary ="积分流水")
    @GetMapping("/records")
    public R<PageResult<PointsRecord>> getRecords(PageQuery query,
                                                   @RequestParam(required = false) Integer pointsType) {
        return R.ok(pointsService.getRecords(query, pointsType));
    }

    @Operation(summary ="签到")
    @PostMapping("/sign-in")
    public R<SignInVO> signIn() {
        return R.ok(pointsService.signIn());
    }
}
