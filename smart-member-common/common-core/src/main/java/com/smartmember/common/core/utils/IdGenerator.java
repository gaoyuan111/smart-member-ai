package com.smartmember.common.core.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ID生成器
 */
public class IdGenerator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicLong SEQUENCE = new AtomicLong(0);
    private static String LAST_DATE = "";

    private IdGenerator() {}

    /**
     * 生成会员编号: MEM + 日期 + 6位序号
     */
    public static synchronized String generateMemberNo() {
        String today = LocalDate.now().format(DATE_FMT);
        if (!today.equals(LAST_DATE)) {
            LAST_DATE = today;
            SEQUENCE.set(0);
        }
        long seq = SEQUENCE.incrementAndGet();
        return "MEM" + today + String.format("%06d", seq);
    }

    /**
     * 生成订单号: 前缀 + 日期 + 8位序号
     */
    public static synchronized String generateOrderNo(String prefix) {
        String today = LocalDate.now().format(DATE_FMT);
        if (!today.equals(LAST_DATE)) {
            LAST_DATE = today;
            SEQUENCE.set(0);
        }
        long seq = SEQUENCE.incrementAndGet();
        return prefix + today + String.format("%08d", seq);
    }

    /**
     * 生成优惠券码
     */
    public static synchronized String generateCouponCode() {
        String today = LocalDate.now().format(DATE_FMT);
        if (!today.equals(LAST_DATE)) {
            LAST_DATE = today;
            SEQUENCE.set(0);
        }
        long seq = SEQUENCE.incrementAndGet();
        return "CP" + today + String.format("%06d", seq);
    }
}
