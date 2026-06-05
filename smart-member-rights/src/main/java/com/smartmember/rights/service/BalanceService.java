package com.smartmember.rights.service;

import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.rights.domain.entity.BalancePackage;
import com.smartmember.rights.domain.entity.BalanceRecord;

import java.util.List;

/**
 * 储值服务接口
 */
public interface BalanceService {

    /** 获取充值套餐列表 */
    List<BalancePackage> listPackages();

    /** 创建套餐 */
    void createPackage(BalancePackage pkg);

    /** 更新套餐 */
    void updatePackage(BalancePackage pkg);

    /** 储值流水(分页) */
    PageResult<BalanceRecord> getRecords(PageQuery query, Long memberId);
}
