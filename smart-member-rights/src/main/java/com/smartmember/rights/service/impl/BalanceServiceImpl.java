package com.smartmember.rights.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.security.utils.SecurityUtils;
import com.smartmember.rights.domain.entity.BalancePackage;
import com.smartmember.rights.domain.entity.BalanceRecord;
import com.smartmember.rights.mapper.BalancePackageMapper;
import com.smartmember.rights.mapper.BalanceRecordMapper;
import com.smartmember.rights.service.BalanceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BalanceServiceImpl implements BalanceService {

    @Resource
    private BalancePackageMapper packageMapper;

    @Resource
    private BalanceRecordMapper recordMapper;

    @Override
    public List<BalancePackage> listPackages() {
        LambdaQueryWrapper<BalancePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BalancePackage::getStatus, 1).orderByAsc(BalancePackage::getSortOrder);
        return packageMapper.selectList(wrapper);
    }

    @Override
    public void createPackage(BalancePackage pkg) {
        packageMapper.insert(pkg);
    }

    @Override
    public void updatePackage(BalancePackage pkg) {
        packageMapper.updateById(pkg);
    }

    @Override
    public PageResult<BalanceRecord> getRecords(PageQuery query, Long memberId) {
        Long currentMemberId = memberId != null ? memberId : SecurityUtils.getUserId();
        Page<BalanceRecord> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<BalanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BalanceRecord::getMemberId, currentMemberId)
                .orderByDesc(BalanceRecord::getCreateTime);

        recordMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }
}
