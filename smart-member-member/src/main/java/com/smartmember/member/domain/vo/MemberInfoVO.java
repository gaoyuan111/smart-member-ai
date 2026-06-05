package com.smartmember.member.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员详情信息
 */
@Data
public class MemberInfoVO {

    private Long memberId;
    private String memberNo;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer gender;
    private LocalDate birthday;
    private Long levelId;
    private String levelName;
    private BigDecimal discountRate;
    private Long points;
    private Long totalPoints;
    private BigDecimal balance;
    private BigDecimal totalConsume;
    private BigDecimal monthConsume;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registerTime;

    private List<String> tags;
}
