package com.lxy.demo.define.annotation;

import java.lang.annotation.*;

/**
 * 服务优先级注解
 * 数值越小优先级越高，默认为0
 * 用于多个SPI实现时按优先级排序选择
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Priority {
    int value() default 0;
}
