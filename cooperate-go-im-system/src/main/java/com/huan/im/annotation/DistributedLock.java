package com.huan.im.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DistributedLock {
    /**
     * 锁的Key，支持SpEL表达式，如 "order:#userId"
     */
    String key();

    /**
     * 获取锁的最大等待时间，默认0（不等待，获取不到直接抛异常）
     */
    long waitTime() default 0;

    /**
     * 锁的自动释放时间，默认-1（开启看门狗自动续期机制）
     */
    long leaseTime() default -1;

    TimeUnit timeUnit() default TimeUnit.SECONDS;
}
