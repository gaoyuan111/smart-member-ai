package com.smartmember.member.controller;

import com.smartmember.common.core.result.R;
import com.smartmember.member.domain.dto.MemberLoginDTO;
import com.smartmember.member.domain.dto.MemberRegisterDTO;
import com.smartmember.member.domain.vo.MemberLoginVO;
import com.smartmember.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 会员认证接口
 */
@Tag(name = "会员认证")
@RestController
@RequestMapping("/api/member/auth")
public class MemberAuthController {

    @Resource
    private MemberService memberService;

    @Operation(summary ="会员注册")
    @PostMapping("/register")
    public R<MemberLoginVO> register(@Valid @RequestBody MemberRegisterDTO dto) {
        return R.ok(memberService.register(dto));
    }

    @Operation(summary ="会员登录")
    @PostMapping("/login")
    public R<MemberLoginVO> login(@Valid @RequestBody MemberLoginDTO dto) {
        return R.ok(memberService.login(dto));
    }

    @Operation(summary ="刷新Token")
    @PostMapping("/refresh")
    public R<MemberLoginVO> refreshToken(@RequestParam String refreshToken) {
        return R.ok(memberService.refreshToken(refreshToken));
    }

    @Operation(summary ="发送验证码(模拟)")
    @PostMapping("/sms-code")
    public R<Void> sendSmsCode(@RequestParam String phone) {
        // 实际项目中对接短信服务商，此处模拟返回
        return R.ok("验证码已发送", null);
    }
}
