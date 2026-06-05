package com.smartmember.job.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartmember.rights.domain.entity.MemberCoupon;
import com.smartmember.rights.mapper.MemberCouponMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券过期定时任务
 */
@Slf4j
@Component
public class CouponExpireTask {

    @Resource
    private MemberCouponMapper memberCouponMapper;

    /**
     * 每天凌晨3点执行：处理过期优惠券
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void expireCoupons() {
        log.info("开始执行优惠券过期处理任务...");

        LambdaQueryWrapper<MemberCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCoupon::getCouponStatus, 1) // 未使用
                .lt(MemberCoupon::getExpireTime, LocalDateTime.now());

        List<MemberCoupon> expiredCoupons = memberCouponMapper.selectList(wrapper);

        if (!expiredCoupons.isEmpty()) {
            LambdaUpdateWrapper<MemberCoupon> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(MemberCoupon::getCouponStatus, 1)
                    .lt(MemberCoupon::getExpireTime, LocalDateTime.now())
                    .set(MemberCoupon::getCouponStatus, 3); // 已过期

            memberCouponMapper.update(null, updateWrapper);
            log.info("优惠券过期处理完成: 处理{}张过期券", expiredCoupons.size());
        } else {
            log.info("无过期优惠券需要处理");
        }
    }
}
