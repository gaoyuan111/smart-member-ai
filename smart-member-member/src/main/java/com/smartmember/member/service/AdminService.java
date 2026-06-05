package com.smartmember.member.service;

import com.smartmember.member.domain.dto.AdminLoginDTO;
import com.smartmember.member.domain.vo.AdminLoginVO;

/**
 * 管理员服务接口
 */
public interface AdminService {

    /**
     * 管理员登录
     */
    AdminLoginVO login(AdminLoginDTO dto);
}
