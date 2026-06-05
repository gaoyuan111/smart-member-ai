package com.smartmember.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmember.member.domain.entity.MemberLevel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员等级Mapper
 */
@Mapper
public interface MemberLevelMapper extends BaseMapper<MemberLevel> {
}
