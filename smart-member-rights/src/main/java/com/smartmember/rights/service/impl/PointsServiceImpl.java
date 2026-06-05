package com.smartmember.rights.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.redis.utils.RedisUtils;
import com.smartmember.common.security.utils.SecurityUtils;
import com.smartmember.rights.domain.dto.PointsAdjustDTO;
import com.smartmember.rights.domain.entity.MemberCoupon;
import com.smartmember.rights.domain.entity.PointsRecord;
import com.smartmember.rights.domain.entity.PointsRule;
import com.smartmember.rights.domain.vo.PointsBalanceVO;
import com.smartmember.rights.domain.vo.SignInVO;
import com.smartmember.rights.mapper.PointsRecordMapper;
import com.smartmember.rights.mapper.PointsRuleMapper;
import com.smartmember.rights.service.PointsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class PointsServiceImpl implements PointsService {

    @Resource
    private PointsRecordMapper pointsRecordMapper;

    @Resource
    private PointsRuleMapper pointsRuleMapper;

    @Resource
    private RedisUtils redisUtils;

    private static final String SIGN_IN_KEY = "points:sign_in:";
    private static final String SIGN_STREAK_KEY = "points:sign_streak:";

    @Override
    public PointsBalanceVO getBalance() {
        Long memberId = SecurityUtils.getUserId();

        PointsBalanceVO vo = new PointsBalanceVO();
        // 查询当前有效积分
        Long validPoints = pointsRecordMapper.selectValidPoints(memberId);
        vo.setPoints(validPoints);

        // 查询累计积分
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getMemberId, memberId)
                .gt(PointsRecord::getPoints, 0);
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);
        vo.setTotalPoints(records.stream().mapToLong(PointsRecord::getPoints).sum());

        // 查询即将过期积分
        LambdaQueryWrapper<PointsRecord> expireWrapper = new LambdaQueryWrapper<>();
        expireWrapper.eq(PointsRecord::getMemberId, memberId)
                .gt(PointsRecord::getPoints, 0)
                .gt(PointsRecord::getExpireTime, LocalDateTime.now())
                .le(PointsRecord::getExpireTime, LocalDateTime.now().plusDays(30))
                .orderByAsc(PointsRecord::getExpireTime);
        List<PointsRecord> expiringRecords = pointsRecordMapper.selectList(expireWrapper);
        if (!expiringRecords.isEmpty()) {
            vo.setExpiringPoints(expiringRecords.stream().mapToLong(PointsRecord::getPoints).sum());
            vo.setExpiringDate(expiringRecords.get(0).getExpireTime());
        }

        return vo;
    }

    @Override
    public PageResult<PointsRecord> getRecords(PageQuery query, Integer pointsType) {
        Long memberId = SecurityUtils.getUserId();
        Page<PointsRecord> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getMemberId, memberId);
        if (pointsType != null) {
            wrapper.eq(PointsRecord::getPointsType, pointsType);
        }
        wrapper.orderByDesc(PointsRecord::getCreateTime);

        pointsRecordMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignInVO signIn() {
        Long memberId = SecurityUtils.getUserId();
        String today = LocalDate.now().toString();

        // 检查今日是否已签到
        String signKey = SIGN_IN_KEY + memberId + ":" + today;
        if (Boolean.TRUE.equals(redisUtils.hasKey(signKey))) {
            throw new BusinessException(ResultCode.SIGN_IN_ALREADY);
        }

        // 获取签到规则
        LambdaQueryWrapper<PointsRule> ruleWrapper = new LambdaQueryWrapper<>();
        ruleWrapper.eq(PointsRule::getRuleCode, "SIGN_IN")
                .eq(PointsRule::getStatus, 1);
        PointsRule signRule = pointsRuleMapper.selectOne(ruleWrapper);
        long signPoints = signRule != null ? signRule.getPointsValue() : 10;

        // 计算连续签到天数
        String streakKey = SIGN_STREAK_KEY + memberId;
        String streakStr = (String) redisUtils.get(streakKey);
        int consecutiveDays = streakStr != null ? Integer.parseInt(streakStr) + 1 : 1;

        // 连续签到奖励
        long bonusPoints = 0;
        if (consecutiveDays >= 7) {
            LambdaQueryWrapper<PointsRule> streakWrapper = new LambdaQueryWrapper<>();
            streakWrapper.eq(PointsRule::getRuleCode, "SIGN_STREAK")
                    .eq(PointsRule::getStatus, 1);
            PointsRule streakRule = pointsRuleMapper.selectOne(streakWrapper);
            bonusPoints = streakRule != null ? streakRule.getPointsValue() : 20;
        }

        // 记录积分流水
        long totalAdd = signPoints + bonusPoints;
        PointsRecord record = new PointsRecord();
        record.setMemberId(memberId);
        record.setPoints(totalAdd);
        record.setPointsType(2); // 签到积分
        record.setBizType("SIGN_IN");
        record.setBeforePoints(pointsRecordMapper.selectValidPoints(memberId));
        record.setAfterPoints(record.getBeforePoints() + totalAdd);
        record.setRemark("每日签到" + (bonusPoints > 0 ? "，连续签到" + consecutiveDays + "天奖励" + bonusPoints + "积分" : ""));
        record.setExpireTime(LocalDateTime.now().plusDays(365));
        pointsRecordMapper.insert(record);

        // 更新缓存
        redisUtils.set(signKey, "1", 1, TimeUnit.DAYS);
        redisUtils.set(streakKey, String.valueOf(consecutiveDays), 2, TimeUnit.DAYS);

        // 构建返回
        SignInVO vo = new SignInVO();
        vo.setPoints(signPoints);
        vo.setConsecutiveDays(consecutiveDays);
        vo.setBonusPoints(bonusPoints);
        vo.setTotalPoints(record.getAfterPoints());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustPoints(PointsAdjustDTO dto) {
        // 查询会员当前积分(这里简化处理，实际应该通过Feign调用会员服务)
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getMemberId, dto.getMemberId());
        List<PointsRecord> records = pointsRecordMapper.selectList(wrapper);
        long currentPoints = records.stream().mapToLong(r -> r.getPoints()).sum();

        long adjustPoints = dto.getAdjustType() == 1 ? dto.getPoints() : -dto.getPoints();
        if (adjustPoints < 0 && currentPoints + adjustPoints < 0) {
            throw new BusinessException(ResultCode.POINTS_NOT_ENOUGH);
        }

        PointsRecord record = new PointsRecord();
        record.setMemberId(dto.getMemberId());
        record.setPoints(adjustPoints);
        record.setPointsType(8); // 管理员调整
        record.setBizType("ADMIN_ADJUST");
        record.setBeforePoints(currentPoints);
        record.setAfterPoints(currentPoints + adjustPoints);
        record.setRemark(dto.getReason() != null ? dto.getReason() : "管理员手动调整");
        record.setExpireTime(LocalDateTime.now().plusDays(365));
        pointsRecordMapper.insert(record);

        log.info("积分调整: memberId={}, adjust={}, reason={}", dto.getMemberId(), adjustPoints, dto.getReason());
    }

    @Override
    public List<PointsRule> listRules() {
        LambdaQueryWrapper<PointsRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRule::getStatus, 1).orderByAsc(PointsRule::getId);
        return pointsRuleMapper.selectList(wrapper);
    }

    @Override
    public void createRule(PointsRule rule) {
        pointsRuleMapper.insert(rule);
    }

    @Override
    public void updateRule(PointsRule rule) {
        pointsRuleMapper.updateById(rule);
    }
}
