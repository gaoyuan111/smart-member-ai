package com.smartmember.member.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 管理员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_admin")
public class Admin extends BaseEntity {

    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private String roleIds;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private String lastLoginIp;
}
