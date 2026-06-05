package com.smartmember.rights.controller;

import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.rights.domain.dto.PointsAdjustDTO;
import com.smartmember.rights.domain.entity.PointsRule;
import com.smartmember.rights.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 积分管理接口(管理后台)
 */
@Tag(name = "积分管理-后台")
@RestController
@RequestMapping("/api/admin/points")
@RequireAdmin
public class AdminPointsController {

    @Resource
    private PointsService pointsService;

    @Operation(summary ="积分规则列表")
    @GetMapping("/rules")
    public R<List<PointsRule>> listRules() {
        return R.ok(pointsService.listRules());
    }

    @Operation(summary ="创建积分规则")
    @PostMapping("/rules")
    public R<Void> createRule(@RequestBody PointsRule rule) {
        pointsService.createRule(rule);
        return R.ok();
    }

    @Operation(summary ="更新积分规则")
    @PutMapping("/rules/{id}")
    public R<Void> updateRule(@PathVariable Long id, @RequestBody PointsRule rule) {
        rule.setId(id);
        pointsService.updateRule(rule);
        return R.ok();
    }

    @Operation(summary ="调整会员积分")
    @PostMapping("/adjust")
    public R<Void> adjustPoints(@Valid @RequestBody PointsAdjustDTO dto) {
        pointsService.adjustPoints(dto);
        return R.ok();
    }
}
