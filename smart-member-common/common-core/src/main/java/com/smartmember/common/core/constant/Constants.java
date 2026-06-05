package com.smartmember.common.core.constant;

/**
 * 系统常量
 */
public final class Constants {

    private Constants() {}

    /** Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** 请求头Token key */
    public static final String HEADER_TOKEN = "Authorization";

    /** 会员Token Redis前缀 */
    public static final String MEMBER_TOKEN_PREFIX = "member:token:";

    /** 管理员Token Redis前缀 */
    public static final String ADMIN_TOKEN_PREFIX = "admin:token:";

    /** 验证码Redis前缀 */
    public static final String SMS_CODE_PREFIX = "sms:code:";

    /** 分布式锁前缀 */
    public static final String LOCK_PREFIX = "lock:";

    /** 幂等键前缀 */
    public static final String IDEMPOTENT_PREFIX = "idempotent:";

    /** 会员编号前缀 */
    public static final String MEMBER_NO_PREFIX = "MEM";

    /** 订单号前缀 */
    public static final String ORDER_NO_PREFIX = "ORD";

    /** 充值订单号前缀 */
    public static final String RECHARGE_ORDER_PREFIX = "RC";

    /** 优惠券码前缀 */
    public static final String COUPON_CODE_PREFIX = "CP";

    /** 默认等级ID */
    public static final Long DEFAULT_LEVEL_ID = 1L;

    /** 是 */
    public static final Integer YES = 1;

    /** 否 */
    public static final Integer NO = 0;

    /** 状态-正常 */
    public static final Integer STATUS_NORMAL = 1;

    /** 状态-禁用 */
    public static final Integer STATUS_DISABLED = 0;

    /** 会员状态-冻结 */
    public static final Integer MEMBER_FROZEN = 2;

    /** 会员状态-注销 */
    public static final Integer MEMBER_LOGOUT = 3;
}
