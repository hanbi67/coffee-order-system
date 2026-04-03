package com.example.coffeeorder.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OptimisticLock {

    // 최대 재시도 횟수
    int maxRetry() default 5;

    // 재시도 시 대기 시간 (ms)
    long retryDelayMs() default 100;
}
