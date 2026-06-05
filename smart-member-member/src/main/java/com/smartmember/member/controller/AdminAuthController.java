package com.smartmember.member.controller;

import com.smartmember.common.core.result.R;
import com.smartmember.member.domain.dto.AdminLoginDTO;
import com.smartmember.member.domain.vo.AdminLoginVO;
import com.smartmember.member.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 管理员认证接口
 */
@Tag(name = "管理员认证")
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    @Resource
    private AdminService adminService;

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public R<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO dto) {
        return R.ok(adminService.login(dto));
    }
}
