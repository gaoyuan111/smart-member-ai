package com.smartmember.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmember.member.domain.entity.MemberLevelLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 等级变更记录Mapper
 */
@Mapper
public interface MemberLevelLogMapper extends BaseMapper<MemberLevelLog> {
}
