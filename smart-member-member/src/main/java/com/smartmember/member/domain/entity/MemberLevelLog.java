package com.smartmember.member.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会员等级变更记录
 */
@Data
@TableName("t_member_level_log")
public class MemberLevelLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private Long oldLevelId;
    private Long newLevelId;
    private Integer changeType;
    private String changeReason;
    private Long operatorId;
    private LocalDateTime createTime;
}
