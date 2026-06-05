package com.smartmember.member.controller;

import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.member.domain.dto.MemberUpdateDTO;
import com.smartmember.member.domain.vo.MemberInfoVO;
import com.smartmember.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 会员信息接口(会员端)
 */
@Tag(name = "会员信息")
@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Resource
    private MemberService memberService;

    @Operation(summary ="获取当前会员信息")
    @RequireMember
    @GetMapping("/info")
    public R<MemberInfoVO> getMemberInfo() {
        return R.ok(memberService.getMemberInfo());
    }

    @Operation(summary ="更新会员信息")
    @RequireMember
    @PutMapping("/info")
    public R<Void> updateMemberInfo(@Valid @RequestBody MemberUpdateDTO dto) {
        memberService.updateMemberInfo(dto);
        return R.ok();
    }
}
