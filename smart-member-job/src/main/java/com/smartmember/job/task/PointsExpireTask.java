package com.smartmember.job.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmember.rights.domain.entity.PointsRecord;
import com.smartmember.rights.mapper.PointsRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分过期清理定时任务
 */
@Slf4j
@Component
public class PointsExpireTask {

    @Resource
    private PointsRecordMapper pointsRecordMapper;

    /**
     * 每天凌晨2点执行：清理过期积分
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void expirePoints() {
        log.info("开始执行积分过期清理任务...");

        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(PointsRecord::getPoints, 0)
                .lt(PointsRecord::getExpireTime, LocalDateTime.now())
                .isNull(PointsRecord::getBizType); // 只处理未标记过期的

        List<PointsRecord> expiredRecords = pointsRecordMapper.selectList(wrapper);
        int count = 0;

        for (PointsRecord record : expiredRecords) {
            // 插入一条过期扣减记录
            PointsRecord expireRecord = new PointsRecord();
            expireRecord.setMemberId(record.getMemberId());
            expireRecord.setPoints(-record.getPoints());
            expireRecord.setPointsType(7); // 过期清零
            expireRecord.setBizType("EXPIRE");
            expireRecord.setBizId(String.valueOf(record.getId()));
            expireRecord.setBeforePoints(record.getPoints());
            expireRecord.setAfterPoints(0L);
            expireRecord.setRemark("积分过期自动清零");
            expireRecord.setExpireTime(record.getExpireTime());
            pointsRecordMapper.insert(expireRecord);
            count++;
        }

        log.info("积分过期清理完成: 处理{}条过期积分", count);
    }
}
