package com.smartmember.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmember.member.domain.entity.Member;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员Mapper
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
