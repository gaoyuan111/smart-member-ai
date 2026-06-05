package com.smartmember.member.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.core.utils.IdGenerator;
import com.smartmember.common.redis.utils.RedisUtils;
import com.smartmember.common.security.utils.JwtUtils;
import com.smartmember.common.security.utils.SecurityUtils;
import com.smartmember.member.domain.dto.*;
import com.smartmember.member.domain.entity.Member;
import com.smartmember.member.domain.entity.MemberLevel;
import com.smartmember.member.domain.vo.MemberInfoVO;
import com.smartmember.member.domain.vo.MemberLoginVO;
import com.smartmember.member.mapper.MemberLevelMapper;
import com.smartmember.member.mapper.MemberMapper;
import com.smartmember.member.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MemberServiceImpl implements MemberService {

    @Resource
    private MemberMapper memberMapper;

    @Resource
    private MemberLevelMapper levelMapper;

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private RedisUtils redisUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberLoginVO register(MemberRegisterDTO dto) {
        // 验证短信验证码
        String cacheCode = (String) redisUtils.get(Constants.SMS_CODE_PREFIX + dto.getPhone());
        if (cacheCode == null || !cacheCode.equals(dto.getSmsCode())) {
            throw new BusinessException(ResultCode.SMS_CODE_ERROR);
        }

        // 检查手机号是否已注册
        String phoneHash = DigestUtil.md5Hex(dto.getPhone());
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhoneHash, phoneHash);
        if (memberMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.PHONE_ALREADY_REGISTERED);
        }

        // 创建会员
        Member member = new Member();
        member.setMemberNo(IdGenerator.generateMemberNo());
        member.setPhone(dto.getPhone());
        member.setPhoneHash(phoneHash);
        if (StrUtil.isNotBlank(dto.getPassword())) {
            member.setPassword(DigestUtil.bcrypt(dto.getPassword()));
        }
        member.setNickname(StrUtil.isNotBlank(dto.getNickname()) ? dto.getNickname() : "会员" + dto.getPhone().substring(7));
        member.setLevelId(Constants.DEFAULT_LEVEL_ID);
        member.setPoints(0L);
        member.setTotalPoints(0L);
        member.setTotalConsume(BigDecimal.ZERO);
        member.setMonthConsume(BigDecimal.ZERO);
        member.setBalance(BigDecimal.ZERO);
        member.setStatus(Constants.STATUS_NORMAL);
        member.setRegisterSource(1);
        member.setRegisterTime(LocalDateTime.now());

        memberMapper.insert(member);

        // 删除验证码缓存
        redisUtils.delete(Constants.SMS_CODE_PREFIX + dto.getPhone());

        // 生成Token
        return generateLoginVO(member);
    }

    @Override
    public MemberLoginVO login(MemberLoginDTO dto) {
        // 查询会员
        String phoneHash = DigestUtil.md5Hex(dto.getPhone());
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhoneHash, phoneHash);
        Member member = memberMapper.selectOne(wrapper);

        if (member == null) {
            throw new BusinessException(ResultCode.MEMBER_NOT_FOUND);
        }
        if (Constants.MEMBER_FROZEN.equals(member.getStatus())) {
            throw new BusinessException(ResultCode.MEMBER_FROZEN);
        }
        if (Constants.MEMBER_LOGOUT.equals(member.getStatus())) {
            throw new BusinessException(ResultCode.MEMBER_LOGOUT);
        }

        // 验证登录方式
        if (dto.getLoginType() != null && dto.getLoginType() == 2) {
            // 验证码登录
            String cacheCode = (String) redisUtils.get(Constants.SMS_CODE_PREFIX + dto.getPhone());
            if (cacheCode == null || !cacheCode.equals(dto.getSmsCode())) {
                throw new BusinessException(ResultCode.SMS_CODE_ERROR);
            }
            redisUtils.delete(Constants.SMS_CODE_PREFIX + dto.getPhone());
        } else {
            // 密码登录
            if (StrUtil.isBlank(dto.getPassword())) {
                throw new BusinessException(ResultCode.PASSWORD_ERROR);
            }
            if (StrUtil.isBlank(member.getPassword()) || !DigestUtil.bcryptCheck(dto.getPassword(), member.getPassword())) {
                throw new BusinessException(ResultCode.PASSWORD_ERROR);
            }
        }

        // 更新最后登录时间
        member.setLastLoginTime(LocalDateTime.now());
        memberMapper.updateById(member);

        return generateLoginVO(member);
    }

    @Override
    public MemberLoginVO refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!"refresh".equals(jwtUtils.getTokenType(refreshToken))) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        Long userId = jwtUtils.getUserId(refreshToken);
        Member member = memberMapper.selectById(userId);
        if (member == null || !Constants.STATUS_NORMAL.equals(member.getStatus())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        return generateLoginVO(member);
    }

    @Override
    public MemberInfoVO getMemberInfo() {
        Long userId = SecurityUtils.getUserId();
        Member member = memberMapper.selectById(userId);
        if (member == null) {
            throw new BusinessException(ResultCode.MEMBER_NOT_FOUND);
        }
        return toMemberInfoVO(member);
    }

    @Override
    public void updateMemberInfo(MemberUpdateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Member member = memberMapper.selectById(userId);
        if (member == null) {
            throw new BusinessException(ResultCode.MEMBER_NOT_FOUND);
        }

        if (StrUtil.isNotBlank(dto.getNickname())) {
            member.setNickname(dto.getNickname());
        }
        if (StrUtil.isNotBlank(dto.getAvatar())) {
            member.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            member.setGender(dto.getGender());
        }
        if (dto.getBirthday() != null) {
            member.setBirthday(dto.getBirthday());
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            member.setEmail(dto.getEmail());
        }

        memberMapper.updateById(member);
    }

    @Override
    public PageResult<MemberInfoVO> listMembers(MemberQueryDTO dto) {
        Page<Member> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w
                    .like(Member::getPhone, dto.getKeyword())
                    .or().like(Member::getNickname, dto.getKeyword())
                    .or().like(Member::getMemberNo, dto.getKeyword())
            );
        }
        if (dto.getLevelId() != null) {
            wrapper.eq(Member::getLevelId, dto.getLevelId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Member::getStatus, dto.getStatus());
        }
        if (dto.getStartTime() != null) {
            wrapper.ge(Member::getCreateTime, dto.getStartTime().atStartOfDay());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(Member::getCreateTime, dto.getEndTime().plusDays(1).atStartOfDay());
        }

        wrapper.orderByDesc(Member::getCreateTime);
        memberMapper.selectPage(page, wrapper);

        return PageResult.of(page.getTotal(), page.getRecords().stream()
                .map(this::toMemberInfoVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Override
    public MemberInfoVO getMemberDetail(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new BusinessException(ResultCode.MEMBER_NOT_FOUND);
        }
        return toMemberInfoVO(member);
    }

    @Override
    public void updateMemberStatus(Long id, Integer status, String reason) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new BusinessException(ResultCode.MEMBER_NOT_FOUND);
        }
        member.setStatus(status);
        memberMapper.updateById(member);
        log.info("会员状态变更: memberId={}, status={}, reason={}", id, status, reason);
    }

    // ==================== 私有方法 ====================

    private MemberLoginVO generateLoginVO(Member member) {
        String token = jwtUtils.generateAccessToken(member.getId(), member.getNickname(), "member");
        String refreshToken = jwtUtils.generateRefreshToken(member.getId(), member.getNickname(), "member");

        // Token存入Redis
        redisUtils.set(Constants.MEMBER_TOKEN_PREFIX + member.getId(), token, 2, TimeUnit.HOURS);

        // 查询等级名称
        MemberLevel level = levelMapper.selectById(member.getLevelId());
        String levelName = level != null ? level.getLevelName() : "普通会员";

        MemberLoginVO vo = new MemberLoginVO();
        vo.setMemberId(member.getId());
        vo.setMemberNo(member.getMemberNo());
        vo.setNickname(member.getNickname());
        vo.setAvatar(member.getAvatar());
        vo.setLevelName(levelName);
        vo.setPoints(member.getPoints());
        vo.setBalance(member.getBalance());
        vo.setToken(token);
        vo.setRefreshToken(refreshToken);
        return vo;
    }

    private MemberInfoVO toMemberInfoVO(Member member) {
        MemberLevel level = levelMapper.selectById(member.getLevelId());

        MemberInfoVO vo = new MemberInfoVO();
        vo.setMemberId(member.getId());
        vo.setMemberNo(member.getMemberNo());
        vo.setNickname(member.getNickname());
        vo.setAvatar(member.getAvatar());
        vo.setPhone(maskPhone(member.getPhone()));
        vo.setGender(member.getGender());
        vo.setBirthday(member.getBirthday());
        vo.setLevelId(member.getLevelId());
        vo.setLevelName(level != null ? level.getLevelName() : "普通会员");
        vo.setDiscountRate(level != null ? level.getDiscountRate() : BigDecimal.ONE);
        vo.setPoints(member.getPoints());
        vo.setTotalPoints(member.getTotalPoints());
        vo.setBalance(member.getBalance());
        vo.setTotalConsume(member.getTotalConsume());
        vo.setMonthConsume(member.getMonthConsume());
        vo.setStatus(member.getStatus());
        vo.setRegisterTime(member.getRegisterTime());
        return vo;
    }

    private String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
