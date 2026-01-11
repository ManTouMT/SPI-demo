package com.lxy.demo.define;

import com.lxy.demo.define.annotation.Priority;
import com.lxy.demo.define.annotation.ServiceName;

/**
 * 默认的日志服务实现
 * 当没有找到任何SPI实现时使用此默认实现
 */
@ServiceName("default")
@Priority(Integer.MAX_VALUE)  // 最低优先级
public class DefaultJavaLogService implements JavaLogService {

    public DefaultJavaLogService() {
        s
    }

    @Override
    public void infoLog(String message) {
        System.out.println("[DEFAULT-INFO] " + message);
    }

    @Override
    public void warnLog(String message) {
        System.out.println("[DEFAULT-WARN] " + message);
    }

    @Override
    public void errorLog(String message) {
        System.err.println("[DEFAULT-ERROR] " + message);
    }
}
