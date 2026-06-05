package com.smartmember.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "业务冲突"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 会员业务错误 1xxx
    MEMBER_NOT_FOUND(1001, "会员不存在"),
    MEMBER_ALREADY_EXISTS(1002, "会员已存在"),
    MEMBER_FROZEN(1003, "账号已被冻结"),
    MEMBER_LOGOUT(1004, "账号已注销"),
    PHONE_ALREADY_REGISTERED(1005, "手机号已注册"),
    SMS_CODE_ERROR(1006, "验证码错误或已过期"),
    PASSWORD_ERROR(1007, "密码错误"),
    REAL_NAME_ALREADY(1008, "已实名认证"),

    // 积分业务错误 2xxx
    POINTS_NOT_ENOUGH(2001, "积分不足"),
    POINTS_EXPIRED(2002, "积分已过期"),
    SIGN_IN_ALREADY(2003, "今日已签到"),

    // 优惠券业务错误 3xxx
    COUPON_NOT_FOUND(3001, "优惠券不存在"),
    COUPON_NOT_AVAILABLE(3002, "优惠券不可用"),
    COUPON_ALREADY_USED(3003, "优惠券已使用"),
    COUPON_EXPIRED(3004, "优惠券已过期"),
    COUPON_LIMIT_REACHED(3005, "已达领取上限"),
    COUPON_OUT_OF_STOCK(3006, "优惠券已领完"),

    // 储值业务错误 4xxx
    BALANCE_NOT_ENOUGH(4001, "余额不足"),
    BALANCE_PACKAGE_NOT_FOUND(4002, "套餐不存在"),

    // 订单业务错误 5xxx
    ORDER_NOT_FOUND(5001, "订单不存在"),
    ORDER_ALREADY_PAID(5002, "订单已支付"),
    ORDER_EXPIRED(5003, "订单已过期"),
    ORDER_IDEMPOTENT(5004, "重复请求"),

    // AI业务错误 6xxx
    AI_SERVICE_ERROR(6001, "AI服务异常"),
    AI_DOCUMENT_PARSE_ERROR(6002, "文档解析失败"),
    AI_QUOTA_EXCEEDED(6003, "AI调用额度已用完");

    private final int code;
    private final String message;
}
