package com.smartmember.rights.domain.vo;

import lombok.Data;

/**
 * 签到结果
 */
@Data
public class SignInVO {

    private Long points;
    private Integer consecutiveDays;
    private Long bonusPoints;
    private Long totalPoints;
}
