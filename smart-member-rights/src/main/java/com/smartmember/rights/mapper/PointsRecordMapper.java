package com.smartmember.rights.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmember.rights.domain.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 积分流水Mapper
 */
@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {

    @Select("SELECT COALESCE(SUM(points), 0) FROM t_points_record WHERE member_id = #{memberId} AND points > 0 AND expire_time > NOW()")
    Long selectValidPoints(@Param("memberId") Long memberId);
}
