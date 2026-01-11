package com.lxy.demo.define.loader;

import com.lxy.demo.define.JavaLogService;

import java.util.List;
import java.util.function.Consumer;

/**
 * 组合日志服务
 * 实现广播模式：调用所有SPI实现
 * 典型场景：
 * 1. 同时输出到多个日志系统
 * 2. 责任链模式处理
 * 3. 事件广播通知
 */
public class CompositeLogService implements JavaLogService {

    private final List<JavaLogService> services;

    public CompositeLogService() {
        this.services = EnhancedServiceLoader.getLoader(JavaLogService.class).getAll();
    }

    public CompositeLogService(List<JavaLogService> services) {
        this.services = services;
    }

    @Override
    public void infoLog(String message) {
        broadcast(service -> service.infoLog(message));
    }

    @Override
    public void warnLog(String message) {
        broadcast(service -> service.warnLog(message));
    }

    @Override
    public void errorLog(String message) {
        broadcast(service -> service.errorLog(message));
    }

    /**
     * 广播调用所有服务
     */
    private void broadcast(Consumer<JavaLogService> action) {
        for (JavaLogService service : services) {
            try {
                action.accept(service);
            } catch (Exception e) {
                System.err.println("Service " + service.getClass().getName() + " failed: " + e.getMessage());
            }
        }
    }

    /**
     * 获取所有服务实现
     */
    public List<JavaLogService> getServices() {
        return services;
    }

    /**
     * 获取服务数量
     */
    public int size() {
        return services.size();
    }
}
