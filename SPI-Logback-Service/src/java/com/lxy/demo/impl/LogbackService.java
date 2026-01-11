package com.lxy.demo.impl;

import com.lxy.demo.define.JavaLogService;
import com.lxy.demo.define.annotation.Priority;
import com.lxy.demo.define.annotation.ServiceName;

/**
 * Logback日志服务实现
 * 优先级设为1，比SL4J低
 */
@ServiceName("logback")
@Priority(1)
public class LogbackService implements JavaLogService {
    // 必须提供一个无参构造方法
    public LogbackService() {
    }

    @Override
    public void infoLog(String message) {
        System.out.println("[LOGBACK-INFO] " + message);
    }

    @Override
    public void warnLog(String message) {
        System.out.println("[LOGBACK-WARN] " + message);
    }

    @Override
    public void errorLog(String message) {
        System.err.println("[LOGBACK-ERROR] " + message);
    }
}
