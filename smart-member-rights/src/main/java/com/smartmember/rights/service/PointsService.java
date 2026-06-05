package com.smartmember.rights.service;

import com.smartmember.common.core.page.PageResult;
import com.smartmember.rights.domain.dto.PointsAdjustDTO;
import com.smartmember.rights.domain.entity.PointsRecord;
import com.smartmember.rights.domain.entity.PointsRule;
import com.smartmember.rights.domain.vo.PointsBalanceVO;
import com.smartmember.rights.domain.vo.SignInVO;
import com.smartmember.common.core.page.PageQuery;

import java.util.List;

/**
 * 积分服务接口
 */
public interface PointsService {

    /** 获取积分余额 */
    PointsBalanceVO getBalance();

    /** 获取积分流水(分页) */
    PageResult<PointsRecord> getRecords(PageQuery query, Integer pointsType);

    /** 签到 */
    SignInVO signIn();

    /** 管理员调整积分 */
    void adjustPoints(PointsAdjustDTO dto);

    /** 获取积分规则列表 */
    List<PointsRule> listRules();

    /** 创建积分规则 */
    void createRule(PointsRule rule);

    /** 更新积分规则 */
    void updateRule(PointsRule rule);
}
