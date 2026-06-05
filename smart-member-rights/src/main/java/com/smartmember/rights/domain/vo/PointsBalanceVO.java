package com.smartmember.rights.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分余额信息
 */
@Data
public class PointsBalanceVO {

    private Long points;
    private Long totalPoints;
    private Long expiringPoints;
    private LocalDateTime expiringDate;
}
