package com.lxy.demo.define.annotation;

import java.lang.annotation.*;

/**
 * 服务名称注解
 * 用于标识SPI实现的名称，支持按名称获取特定实现
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ServiceName {
    String value();
}
