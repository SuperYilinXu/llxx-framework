package com.llxx.framework.auth.annotation;

import java.lang.annotation.*;

/**
 * 需要登录注解
 * 标注在方法或类上，表示需要登录才能访问
 * 
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireLogin {
}

