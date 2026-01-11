package com.lxy.demo.define;

import com.lxy.demo.define.loader.CompositeLogService;
import com.lxy.demo.define.loader.EnhancedServiceLoader;

import java.util.List;
import java.util.Optional;

/**
 * 日志服务门面类
 * 提供多种获取SPI实现的方式：
 * 1. 获取优先级最高的实现
 * 2. 按名称获取特定实现
 * 3. 获取所有实现（组合模式）
 * 4. 使用默认实现
 */
public class LoggerService {

    private static final LoggerService LOGGER = new LoggerService();

    private final EnhancedServiceLoader<JavaLogService> loader;
    private final JavaLogService primaryService;

    private LoggerService() {
        // 使用增强的服务加载器
        this.loader = EnhancedServiceLoader.getLoader(JavaLogService.class);
        
        // 设置默认实现，当没有找到任何SPI实现时使用
        this.loader.setDefault(new DefaultJavaLogService());
        
        // 获取优先级最高的服务
        this.primaryService = loader.getFirst();
    }

    // ==================== 基础日志方法 ====================

    public void infoLog(String msg) {
        primaryService.infoLog(msg);
    }

    public void warnLog(String msg) {
        primaryService.warnLog(msg);
    }

    public void errorLog(String msg) {
        primaryService.errorLog(msg);
    }

    // ==================== 静态工厂方法 ====================

    /**
     * 获取单例实例（使用优先级最高的实现）
     */
    public static LoggerService getService() {
        return LOGGER;
    }

    /**
     * 按名称获取特定的日志服务实现
     * @param name 服务名称（@ServiceName注解的值或类名）
     */
    public static JavaLogService getServiceByName(String name) {
        return EnhancedServiceLoader.getLoader(JavaLogService.class).getByName(name);
    }

    /**
     * 按名称获取特定的日志服务实现（可选）
     */
    public static Optional<JavaLogService> getServiceByNameOptional(String name) {
        return EnhancedServiceLoader.getLoader(JavaLogService.class).getByNameOptional(name);
    }

    /**
     * 获取组合服务（广播模式，调用所有实现）
     */
    public static JavaLogService getCompositeService() {
        return new CompositeLogService();
    }

    /**
     * 获取所有可用的服务实现
     */
    public static List<JavaLogService> getAllServices() {
        return EnhancedServiceLoader.getLoader(JavaLogService.class).getAll();
    }

    /**
     * 获取优先级最高的服务实现
     */
    public static JavaLogService getPrimaryService() {
        return LOGGER.primaryService;
    }

    /**
     * 获取默认服务实现
     */
    public static JavaLogService getDefaultService() {
        return new DefaultJavaLogService();
    }

    // ==================== 工具方法 ====================

    /**
     * 检查是否有可用的服务实现
     */
    public static boolean hasService() {
        return EnhancedServiceLoader.getLoader(JavaLogService.class).hasService();
    }

    /**
     * 获取可用服务数量
     */
    public static int getServiceCount() {
        return EnhancedServiceLoader.getLoader(JavaLogService.class).size();
    }

    /**
     * 打印所有可用的服务信息
     */
    public static void printAvailableServices() {
        EnhancedServiceLoader<JavaLogService> loader = EnhancedServiceLoader.getLoader(JavaLogService.class);
        System.out.println("=== Available JavaLogService implementations ===");
        System.out.println("Total count: " + loader.size());
        System.out.println("Available names: " + loader.getAllNames());
        for (JavaLogService service : loader.getAll()) {
            System.out.println("  - " + service.getClass().getName());
        }
        System.out.println("================================================");
    }
}
