package com.smartmember.order.controller;

import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.order.domain.entity.RechargeOrder;
import com.smartmember.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 订单管理接口(管理后台)
 */
@Tag(name = "订单管理-后台")
@RestController
@RequestMapping("/api/admin/order")
@RequireAdmin
public class AdminOrderController {

    @Resource
    private OrderService orderService;

    @Operation(summary ="订单列表")
    @GetMapping("/list")
    public R<PageResult<RechargeOrder>> listOrders(PageQuery query,
                                                    @RequestParam(required = false) Long memberId,
                                                    @RequestParam(required = false) Integer orderStatus) {
        return R.ok(orderService.listOrders(query, memberId, orderStatus));
    }

    @Operation(summary ="订单详情")
    @GetMapping("/{orderNo}")
    public R<RechargeOrder> getOrder(@PathVariable String orderNo) {
        return R.ok(orderService.getOrder(orderNo));
    }

    @Operation(summary ="模拟支付回调")
    @PostMapping("/{orderNo}/pay-callback")
    public R<Void> payCallback(@PathVariable String orderNo) {
        orderService.payCallback(orderNo, "MOCK_" + System.currentTimeMillis());
        return R.ok();
    }
}
