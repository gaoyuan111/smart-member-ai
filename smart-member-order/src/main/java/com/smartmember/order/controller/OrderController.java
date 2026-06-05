package com.smartmember.order.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.order.domain.entity.RechargeOrder;
import com.smartmember.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 订单接口(会员端)
 */
@Tag(name = "订单管理")
@RestController
@RequestMapping("/api/member/order")
@RequireMember
public class OrderController {

    @Resource
    private OrderService orderService;

    @Operation(summary ="我的充值订单")
    @GetMapping("/my")
    public R<PageResult<RechargeOrder>> myOrders(PageQuery query) {
        return R.ok(orderService.myOrders(query));
    }

    @Operation(summary ="订单详情")
    @GetMapping("/{orderNo}")
    public R<RechargeOrder> getOrder(@PathVariable String orderNo) {
        return R.ok(orderService.getOrder(orderNo));
    }
}
