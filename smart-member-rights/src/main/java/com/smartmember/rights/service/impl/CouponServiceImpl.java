package com.smartmember.rights.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.core.utils.IdGenerator;
import com.smartmember.common.redis.utils.RedisUtils;
import com.smartmember.common.redis.utils.RedissonLockUtils;
import com.smartmember.common.security.utils.SecurityUtils;
import com.smartmember.rights.domain.dto.CouponIssueDTO;
import com.smartmember.rights.domain.dto.CouponTemplateDTO;
import com.smartmember.rights.domain.dto.CouponUseDTO;
import com.smartmember.rights.domain.entity.CouponTemplate;
import com.smartmember.rights.domain.entity.MemberCoupon;
import com.smartmember.rights.domain.vo.CouponClaimVO;
import com.smartmember.rights.domain.vo.CouponUseVO;
import com.smartmember.rights.mapper.CouponTemplateMapper;
import com.smartmember.rights.mapper.MemberCouponMapper;
import com.smartmember.rights.service.CouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
public class CouponServiceImpl implements CouponService {

    @Resource
    private CouponTemplateMapper templateMapper;

    @Resource
    private MemberCouponMapper memberCouponMapper;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private RedissonLockUtils redissonLockUtils;

    private static final String COUPON_STOCK_KEY = "coupon:stock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTemplate(CouponTemplateDTO dto) {
        CouponTemplate template = new CouponTemplate();
        template.setTemplateName(dto.getTemplateName());
        template.setCouponType(dto.getCouponType());
        template.setDiscountAmount(dto.getDiscountAmount());
        template.setDiscountRate(dto.getDiscountRate());
        template.setMinAmount(dto.getMinAmount());
        template.setMaxDiscount(dto.getMaxDiscount());
        template.setTotalCount(dto.getTotalCount());
        template.setIssuedCount(0);
        template.setUsedCount(0);
        template.setPerLimit(dto.getPerLimit());
        template.setUseScope(dto.getUseScope());
        template.setScopeIds(dto.getScopeIds());
        template.setValidType(dto.getValidType());
        template.setValidStartTime(dto.getValidStartTime());
        template.setValidEndTime(dto.getValidEndTime());
        template.setValidDays(dto.getValidDays());
        template.setReceiveLevelIds(dto.getReceiveLevelIds());
        template.setUseDescription(dto.getUseDescription());
        template.setStatus(1);

        templateMapper.insert(template);

        // 初始化Redis库存
        redisUtils.set(COUPON_STOCK_KEY + template.getId(), dto.getTotalCount());
    }

    @Override
    public void updateTemplate(Long id, CouponTemplateDTO dto) {
        CouponTemplate template = templateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        template.setTemplateName(dto.getTemplateName());
        template.setCouponType(dto.getCouponType());
        template.setDiscountAmount(dto.getDiscountAmount());
        template.setDiscountRate(dto.getDiscountRate());
        template.setMinAmount(dto.getMinAmount());
        template.setMaxDiscount(dto.getMaxDiscount());
        template.setPerLimit(dto.getPerLimit());
        template.setUseScope(dto.getUseScope());
        template.setScopeIds(dto.getScopeIds());
        template.setValidType(dto.getValidType());
        template.setValidStartTime(dto.getValidStartTime());
        template.setValidEndTime(dto.getValidEndTime());
        template.setValidDays(dto.getValidDays());
        template.setReceiveLevelIds(dto.getReceiveLevelIds());
        template.setUseDescription(dto.getUseDescription());
        templateMapper.updateById(template);
    }

    @Override
    public PageResult<CouponTemplate> listTemplates(PageQuery query) {
        Page<CouponTemplate> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(CouponTemplate::getCreateTime);
        templateMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void issueCoupon(Long templateId, CouponIssueDTO dto) {
        CouponTemplate template = templateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }

        // 这里简化处理，实际应该通过MQ异步发放
        if (dto.getMemberIds() != null) {
            for (Long memberId : dto.getMemberIds()) {
                doIssueCoupon(template, memberId);
            }
            log.info("优惠券发放完成: templateId={}, count={}", templateId, dto.getMemberIds().size());
        }
    }

    private void doIssueCoupon(CouponTemplate template, Long memberId) {
        // Redis预扣库存
        Long stock = redisUtils.decrement(COUPON_STOCK_KEY + template.getId());
        if (stock < 0) {
            redisUtils.increment(COUPON_STOCK_KEY + template.getId());
            throw new BusinessException(ResultCode.COUPON_OUT_OF_STOCK);
        }

        // 检查领取上限
        LambdaQueryWrapper<MemberCoupon> limitWrapper = new LambdaQueryWrapper<>();
        limitWrapper.eq(MemberCoupon::getMemberId, memberId)
                .eq(MemberCoupon::getTemplateId, template.getId());
        Long claimed = memberCouponMapper.selectCount(limitWrapper);
        if (claimed >= template.getPerLimit()) {
            redisUtils.increment(COUPON_STOCK_KEY + template.getId());
            throw new BusinessException(ResultCode.COUPON_LIMIT_REACHED);
        }

        // 创建用户券
        MemberCoupon coupon = new MemberCoupon();
        coupon.setMemberId(memberId);
        coupon.setTemplateId(template.getId());
        coupon.setCouponCode(IdGenerator.generateCouponCode());
        coupon.setCouponStatus(1);
        coupon.setReceiveTime(LocalDateTime.now());

        // 计算过期时间
        if (template.getValidType() == 1) {
            coupon.setExpireTime(template.getValidEndTime());
        } else {
            coupon.setExpireTime(LocalDateTime.now().plusDays(template.getValidDays()));
        }

        memberCouponMapper.insert(coupon);

        // 更新已发放数量
        template.setIssuedCount(template.getIssuedCount() + 1);
        templateMapper.updateById(template);
    }

    @Override
    public List<CouponTemplate> getAvailableCoupons() {
        Long memberId = SecurityUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponTemplate::getStatus, 1)
                .apply("issued_count < total_count"); // 还有库存

        // 过滤已过期的固定时间券
        wrapper.and(w -> w
                .eq(CouponTemplate::getValidType, 2) // 领取后N天的不过期
                .or(o -> o.eq(CouponTemplate::getValidType, 1).gt(CouponTemplate::getValidEndTime, now))
        );

        wrapper.orderByDesc(CouponTemplate::getCreateTime);
        return templateMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponClaimVO claimCoupon(Long templateId) {
        Long memberId = SecurityUtils.getUserId();

        // 使用分布式锁防止并发超领
        String lockKey = Constants.LOCK_PREFIX + "coupon:claim:" + templateId + ":" + memberId;
        return redissonLockUtils.lockExecute(lockKey, (Supplier<CouponClaimVO>) () -> {
            CouponTemplate template = templateMapper.selectById(templateId);
            if (template == null || template.getStatus() != 1) {
                throw new BusinessException(ResultCode.COUPON_NOT_AVAILABLE);
            }

            // 检查库存
            if (template.getIssuedCount() >= template.getTotalCount()) {
                throw new BusinessException(ResultCode.COUPON_OUT_OF_STOCK);
            }

            // 检查领取上限
            LambdaQueryWrapper<MemberCoupon> limitWrapper = new LambdaQueryWrapper<>();
            limitWrapper.eq(MemberCoupon::getMemberId, memberId)
                    .eq(MemberCoupon::getTemplateId, templateId);
            Long claimed = memberCouponMapper.selectCount(limitWrapper);
            if (claimed >= template.getPerLimit()) {
                throw new BusinessException(ResultCode.COUPON_LIMIT_REACHED);
            }

            // 检查有效期
            LocalDateTime now = LocalDateTime.now();
            if (template.getValidType() == 1 && template.getValidEndTime() != null && template.getValidEndTime().isBefore(now)) {
                throw new BusinessException(ResultCode.COUPON_EXPIRED);
            }

            // Redis扣库存
            Long stock = redisUtils.decrement(COUPON_STOCK_KEY + templateId);
            if (stock < 0) {
                redisUtils.increment(COUPON_STOCK_KEY + templateId);
                throw new BusinessException(ResultCode.COUPON_OUT_OF_STOCK);
            }

            // 创建用户券
            MemberCoupon coupon = new MemberCoupon();
            coupon.setMemberId(memberId);
            coupon.setTemplateId(templateId);
            coupon.setCouponCode(IdGenerator.generateCouponCode());
            coupon.setCouponStatus(1);
            coupon.setReceiveTime(now);
            if (template.getValidType() == 1) {
                coupon.setExpireTime(template.getValidEndTime());
            } else {
                coupon.setExpireTime(now.plusDays(template.getValidDays()));
            }
            memberCouponMapper.insert(coupon);

            // 更新发放数
            template.setIssuedCount(template.getIssuedCount() + 1);
            templateMapper.updateById(template);

            // 构建返回
            CouponClaimVO vo = new CouponClaimVO();
            vo.setCouponId(coupon.getId());
            vo.setCouponCode(coupon.getCouponCode());
            vo.setTemplateName(template.getTemplateName());
            vo.setDiscountAmount(template.getDiscountAmount());
            vo.setExpireTime(coupon.getExpireTime());
            return vo;
        });
    }

    @Override
    public PageResult<MemberCoupon> getMyCoupons(Integer status, PageQuery query) {
        Long memberId = SecurityUtils.getUserId();
        Page<MemberCoupon> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<MemberCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCoupon::getMemberId, memberId);
        if (status != null) {
            wrapper.eq(MemberCoupon::getCouponStatus, status);
        }
        wrapper.orderByDesc(MemberCoupon::getCreateTime);

        memberCouponMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponUseVO useCoupon(CouponUseDTO dto) {
        Long memberId = SecurityUtils.getUserId();

        MemberCoupon coupon = memberCouponMapper.selectById(dto.getCouponId());
        if (coupon == null || !coupon.getMemberId().equals(memberId)) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        if (coupon.getCouponStatus() != 1) {
            throw new BusinessException(ResultCode.COUPON_ALREADY_USED);
        }
        if (coupon.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.COUPON_EXPIRED);
        }

        // 查询券模板
        CouponTemplate template = templateMapper.selectById(coupon.getTemplateId());
        if (template == null) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }

        // 校验最低消费
        if (template.getMinAmount() != null && dto.getOrderAmount().compareTo(template.getMinAmount()) < 0) {
            throw new BusinessException(ResultCode.COUPON_NOT_AVAILABLE.getCode(),
                    "订单金额不满足最低消费" + template.getMinAmount() + "元");
        }

        // 计算优惠金额
        BigDecimal discountAmount;
        if (template.getCouponType() == 1) {
            // 满减券
            discountAmount = template.getDiscountAmount();
        } else if (template.getCouponType() == 2) {
            // 折扣券
            discountAmount = dto.getOrderAmount().multiply(BigDecimal.ONE.subtract(template.getDiscountRate()));
            if (template.getMaxDiscount() != null && template.getMaxDiscount().compareTo(BigDecimal.ZERO) > 0) {
                discountAmount = discountAmount.min(template.getMaxDiscount());
            }
        } else {
            // 无门槛券
            discountAmount = template.getDiscountAmount();
        }

        // 更新券状态
        coupon.setCouponStatus(2);
        coupon.setUsedAmount(dto.getOrderAmount());
        coupon.setUsedDiscount(discountAmount);
        coupon.setUseTime(LocalDateTime.now());
        memberCouponMapper.updateById(coupon);

        // 更新已使用数
        template.setUsedCount(template.getUsedCount() + 1);
        templateMapper.updateById(template);

        CouponUseVO vo = new CouponUseVO();
        vo.setCouponId(coupon.getId());
        vo.setDiscountAmount(discountAmount);
        vo.setPayAmount(dto.getOrderAmount().subtract(discountAmount));
        return vo;
    }
}
