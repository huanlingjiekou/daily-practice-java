package com.huan.im.aop;

import com.huan.im.annotation.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class DistributedLockAspect {

    @Autowired
    private RedissonClient redissonClient;

    // 使用 ThreadLocal 存储当前线程持有的锁对象
    private static final ThreadLocal<RLock> CURRENT_LOCK = new ThreadLocal<>();

    /**
     * 提供给业务调用的确认锁状态的方法
     * @return true: 当前线程依然持有该锁; false: 锁已丢失
     */
    public static boolean isLockHeld() {
        RLock lock = CURRENT_LOCK.get();
        return lock != null && lock.isHeldByCurrentThread();
    }

    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) throws Throwable {
        String lockKey = "lock:distributed"+distributedLock.key();
        // 实际项目中可在此处解析 SpEL 表达式，这里简化处理
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(
                    distributedLock.waitTime(),
                    distributedLock.leaseTime(),
                    distributedLock.timeUnit()
            );

            if (!acquired) {
                throw new RuntimeException("获取分布式锁失败，Key: " + lockKey);
            }

            // 加锁成功，将锁对象存入 ThreadLocal
            CURRENT_LOCK.set(lock);

            // 执行业务逻辑
            return joinPoint.proceed();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断");
        } finally {
            // 只有当前线程持有锁时才释放，防止误删
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            // 清理 ThreadLocal，防止内存泄漏
            CURRENT_LOCK.remove();
        }
    }
}
