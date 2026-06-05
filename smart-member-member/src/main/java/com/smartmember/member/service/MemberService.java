package com.smartmember.member.service;

import com.smartmember.common.core.page.PageResult;
import com.smartmember.member.domain.dto.*;
import com.smartmember.member.domain.vo.MemberInfoVO;
import com.smartmember.member.domain.vo.MemberLoginVO;

/**
 * 会员服务接口
 */
public interface MemberService {

    /**
     * 会员注册
     */
    MemberLoginVO register(MemberRegisterDTO dto);

    /**
     * 会员登录
     */
    MemberLoginVO login(MemberLoginDTO dto);

    /**
     * 刷新Token
     */
    MemberLoginVO refreshToken(String refreshToken);

    /**
     * 获取当前会员信息
     */
    MemberInfoVO getMemberInfo();

    /**
     * 更新会员信息
     */
    void updateMemberInfo(MemberUpdateDTO dto);

    /**
     * 会员列表(管理后台)
     */
    PageResult<MemberInfoVO> listMembers(MemberQueryDTO dto);

    /**
     * 会员详情(管理后台)
     */
    MemberInfoVO getMemberDetail(Long id);

    /**
     * 修改会员状态
     */
    void updateMemberStatus(Long id, Integer status, String reason);
}
