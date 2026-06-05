package com.smartmember.common.redis.utils;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson分布式锁工具
 */
@Slf4j
@Component
public class RedissonLockUtils {

    @Resource
    private RedissonClient redissonClient;

    /**
     * 加锁执行(带返回值)
     */
    public <T> T lockExecute(String lockKey, long waitTime, long leaseTime, TimeUnit unit, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean locked = lock.tryLock(waitTime, leaseTime, unit);
            if (!locked) {
                log.warn("获取分布式锁失败: {}", lockKey);
                return null;
            }
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("分布式锁中断: {}", lockKey, e);
            return null;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 加锁执行(无返回值)
     */
    public void lockExecute(String lockKey, long waitTime, long leaseTime, TimeUnit unit, Runnable runnable) {
        lockExecute(lockKey, waitTime, leaseTime, unit, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 简化调用: 默认等待3秒, 持有30秒
     */
    public <T> T lockExecute(String lockKey, Supplier<T> supplier) {
        return lockExecute(lockKey, 3, 30, TimeUnit.SECONDS, supplier);
    }
}
