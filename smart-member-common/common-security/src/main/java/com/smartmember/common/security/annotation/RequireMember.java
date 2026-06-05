package com.smartmember.common.security.annotation;

import java.lang.annotation.*;

/**
 * 需要会员身份注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireMember {
}
