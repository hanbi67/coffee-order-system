package com.example.coffeeorder.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RedissonLock {

    // prefix
    String key();

    // 락 획득 대기 시간 (ms) - 대기 없이 즉시 실패
    long waitTime() default 0;

    // 락 유지 시간 (ms) - TTL
    long leaseTime() default 3000;
}
