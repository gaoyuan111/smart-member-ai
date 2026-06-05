package com.smartmember.job.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartmember.member.domain.entity.Member;
import com.smartmember.member.domain.entity.MemberLevel;
import com.smartmember.member.mapper.MemberLevelMapper;
import com.smartmember.member.mapper.MemberMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员等级月度结算定时任务
 */
@Slf4j
@Component
public class MemberLevelTask {

    @Resource
    private MemberMapper memberMapper;

    @Resource
    private MemberLevelMapper levelMapper;

    /**
     * 每月1号凌晨4点执行：等级保级/降级检查
     */
    @Scheduled(cron = "0 0 4 1 * ?")
    public void levelCheck() {
        log.info("开始执行会员等级月度结算...");

        // 查询所有等级及其保级条件
        List<MemberLevel> levels = levelMapper.selectList(
                new LambdaQueryWrapper<MemberLevel>().eq(MemberLevel::getStatus, 1).orderByAsc(MemberLevel::getLevelSort)
        );

        int downgraded = 0;

        for (MemberLevel level : levels) {
            if (level.getMonthProtectAmount() == null || level.getMonthProtectAmount().compareTo(BigDecimal.ZERO) <= 0) {
                continue; // 普通会员无保级要求
            }

            // 查找该等级下本月消费未达标的会员
            LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Member::getLevelId, level.getId())
                    .eq(Member::getStatus, 1)
                    .lt(Member::getMonthConsume, level.getMonthProtectAmount());

            List<Member> members = memberMapper.selectList(wrapper);

            for (Member member : members) {
                // 降级到上一级
                Long prevLevelId = findPrevLevel(levels, level.getId());
                if (prevLevelId != null) {
                    member.setLevelId(prevLevelId);
                    member.setMonthConsume(BigDecimal.ZERO); // 重置月消费
                    memberMapper.updateById(member);
                    downgraded++;
                    log.info("会员降级: memberId={}, from={} to={}", member.getId(), level.getId(), prevLevelId);
                }
            }
        }

        // 重置所有会员月消费
        memberMapper.update(null, new LambdaUpdateWrapper<Member>()
                .set(Member::getMonthConsume, BigDecimal.ZERO));

        log.info("会员等级月度结算完成: 降级{}人", downgraded);
    }

    private Long findPrevLevel(List<MemberLevel> levels, Long currentLevelId) {
        for (int i = 1; i < levels.size(); i++) {
            if (levels.get(i).getId().equals(currentLevelId)) {
                return levels.get(i - 1).getId();
            }
        }
        return null;
    }
}
