package com.smartmember.member.controller;

import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.member.domain.dto.MemberQueryDTO;
import com.smartmember.member.domain.vo.MemberInfoVO;
import com.smartmember.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 会员管理接口(管理后台)
 */
@Tag(name = "会员管理")
@RestController
@RequestMapping("/api/admin/member")
@RequireAdmin
public class AdminMemberController {

    @Resource
    private MemberService memberService;

    @Operation(summary ="会员列表")
    @GetMapping("/list")
    public R<PageResult<MemberInfoVO>> listMembers(MemberQueryDTO dto) {
        return R.ok(memberService.listMembers(dto));
    }

    @Operation(summary ="会员详情")
    @GetMapping("/{id}")
    public R<MemberInfoVO> getMemberDetail(@PathVariable Long id) {
        return R.ok(memberService.getMemberDetail(id));
    }

    @Operation(summary ="修改会员状态")
    @PutMapping("/{id}/status")
    public R<Void> updateMemberStatus(@PathVariable Long id,
                                       @RequestParam Integer status,
                                       @RequestParam(required = false) String reason) {
        memberService.updateMemberStatus(id, status, reason);
        return R.ok();
    }
}
