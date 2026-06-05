package com.smartmember.member.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.redis.utils.RedisUtils;
import com.smartmember.common.security.utils.JwtUtils;
import com.smartmember.member.domain.dto.AdminLoginDTO;
import com.smartmember.member.domain.entity.Admin;
import com.smartmember.member.domain.vo.AdminLoginVO;
import com.smartmember.member.mapper.AdminMapper;
import com.smartmember.member.service.AdminService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private RedisUtils redisUtils;

    @Value("${admin.default-permissions:member:view,member:edit,level:view,level:edit,points:view,points:edit,coupon:view,coupon:edit,balance:view,balance:edit,order:view,ai:view,ai:edit,stats:view}")
    private String defaultPermissions;

    @Override
    public AdminLoginVO login(AdminLoginDTO dto) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, dto.getUsername());
        Admin admin = adminMapper.selectOne(wrapper);

        if (admin == null) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        if (Constants.STATUS_DISABLED.equals(admin.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (!DigestUtil.bcryptCheck(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 更新最后登录时间
        admin.setLastLoginTime(LocalDateTime.now());
        adminMapper.updateById(admin);

        // 生成Token
        String token = jwtUtils.generateAccessToken(admin.getId(), admin.getUsername(), "admin");
        redisUtils.set(Constants.ADMIN_TOKEN_PREFIX + admin.getId(), token, 2, TimeUnit.HOURS);

        AdminLoginVO vo = new AdminLoginVO();
        vo.setAdminId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setRealName(admin.getRealName());
        vo.setPermissions(Arrays.asList(defaultPermissions.split(",")));
        vo.setToken(token);
        return vo;
    }
}
