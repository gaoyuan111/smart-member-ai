package com.smartmember.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.core.utils.IdGenerator;
import com.smartmember.common.security.utils.SecurityUtils;
import com.smartmember.order.domain.entity.RechargeOrder;
import com.smartmember.order.mapper.RechargeOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
public class OrderService {

    @Resource
    private RechargeOrderMapper orderMapper;

    /**
     * 创建充值订单
     */
    @Transactional(rollbackFor = Exception.class)
    public RechargeOrder createOrder(Long packageId, BigDecimal payAmount, BigDecimal giftAmount, Long giftPoints, Integer payType) {
        Long memberId = SecurityUtils.getUserId();

        RechargeOrder order = new RechargeOrder();
        order.setOrderNo(IdGenerator.generateOrderNo(Constants.RECHARGE_ORDER_PREFIX));
        order.setMemberId(memberId);
        order.setPackageId(packageId);
        order.setPayAmount(payAmount);
        order.setGiftAmount(giftAmount);
        order.setGiftPoints(giftPoints);
        order.setPayType(payType);
        order.setOrderStatus(0); // 待支付

        orderMapper.insert(order);
        log.info("充值订单创建: orderNo={}, memberId={}, amount={}", order.getOrderNo(), memberId, payAmount);
        return order;
    }

    /**
     * 支付回调(模拟)
     */
    @Transactional(rollbackFor = Exception.class)
    public void payCallback(String orderNo, String thirdTradeNo) {
        LambdaQueryWrapper<RechargeOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargeOrder::getOrderNo, orderNo);
        RechargeOrder order = orderMapper.selectOne(wrapper);

        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getOrderStatus() != 0) {
            log.warn("订单非待支付状态: orderNo={}, status={}", orderNo, order.getOrderStatus());
            return;
        }

        order.setOrderStatus(1); // 已支付
        order.setPayTime(LocalDateTime.now());
        order.setThirdTradeNo(thirdTradeNo);
        orderMapper.updateById(order);

        // TODO: 通过MQ异步处理：增加余额、赠送积分、发放权益
        log.info("订单支付成功: orderNo={}", orderNo);
    }

    /**
     * 订单列表(管理后台)
     */
    public PageResult<RechargeOrder> listOrders(PageQuery query, Long memberId, Integer orderStatus) {
        Page<RechargeOrder> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<RechargeOrder> wrapper = new LambdaQueryWrapper<>();

        if (memberId != null) {
            wrapper.eq(RechargeOrder::getMemberId, memberId);
        }
        if (orderStatus != null) {
            wrapper.eq(RechargeOrder::getOrderStatus, orderStatus);
        }
        wrapper.orderByDesc(RechargeOrder::getCreateTime);

        orderMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    /**
     * 我的订单(会员端)
     */
    public PageResult<RechargeOrder> myOrders(PageQuery query) {
        Long memberId = SecurityUtils.getUserId();
        Page<RechargeOrder> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<RechargeOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargeOrder::getMemberId, memberId)
                .orderByDesc(RechargeOrder::getCreateTime);

        orderMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    /**
     * 订单详情
     */
    public RechargeOrder getOrder(String orderNo) {
        LambdaQueryWrapper<RechargeOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargeOrder::getOrderNo, orderNo);
        return orderMapper.selectOne(wrapper);
    }
}
