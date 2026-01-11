package com.lxy.demo.impl;

import com.lxy.demo.define.JavaLogService;
import com.lxy.demo.define.annotation.Priority;
import com.lxy.demo.define.annotation.ServiceName;

/**
 * SL4J日志服务实现
 * 优先级设为0，最高优先级
 */
@ServiceName("sl4j")
@Priority(0)
public class SL4JService implements JavaLogService {
    // 必须有一个无参构造方法
    public SL4JService() {
    }

    @Override
    public void infoLog(String message) {
        System.out.println("[SL4J-INFO] " + message);
    }

    @Override
    public void warnLog(String message) {
        System.out.println("[SL4J-WARN] " + message);
    }

    @Override
    public void errorLog(String message) {
        System.err.println("[SL4J-ERROR] " + message);
    }
}
