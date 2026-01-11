package com.lxy.demo.client;

import com.lxy.demo.define.JavaLogService;
import com.lxy.demo.define.LoggerService;

import java.util.List;
import java.util.Optional;

/**
 * SPI典型场景用法演示
 * 展示Java SPI机制的各种使用方式
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("    Java SPI 典型场景用法演示");
        System.out.println("========================================\n");

        // 场景1: 基础用法 - 获取优先级最高的实现
        demo1_BasicUsage();

        // 场景2: 按名称获取特定实现
        demo2_GetByName();

        // 场景3: 组合模式 - 广播调用所有实现
        demo3_CompositePattern();

        // 场景4: 遍历所有实现
        demo4_IterateAll();

        // 场景5: 默认实现兜底
        demo5_DefaultFallback();

        // 场景6: 可选获取（避免异常）
        demo6_OptionalGet();

        // 场景7: 服务发现与诊断
        demo7_ServiceDiscovery();
    }

    /**
     * 场景1: 基础用法 - 获取优先级最高的实现
     * 这是最常见的SPI使用方式，自动选择优先级最高的实现
     */
    private static void demo1_BasicUsage() {
        System.out.println("【场景1】基础用法 - 获取优先级最高的实现");
        System.out.println("-".repeat(40));
        
        // 方式1: 通过LoggerService门面类
        LoggerService logger = LoggerService.getService();
        logger.infoLog("通过门面类调用");
        
        // 方式2: 直接获取主服务
        JavaLogService primary = LoggerService.getPrimaryService();
        primary.warnLog("直接获取主服务调用");
        
        System.out.println();
    }

    /**
     * 场景2: 按名称获取特定实现
     * 当需要使用特定的实现时，可以通过名称精确获取
     */
    private static void demo2_GetByName() {
        System.out.println("【场景2】按名称获取特定实现");
        System.out.println("-".repeat(40));
        
        // 通过@ServiceName注解定义的名称获取
        JavaLogService sl4j = LoggerService.getServiceByName("sl4j");
        sl4j.infoLog("指定使用SL4J实现");
        
        JavaLogService logback = LoggerService.getServiceByName("logback");
        logback.infoLog("指定使用Logback实现");
        
        // 也可以通过类名获取
        JavaLogService byClassName = LoggerService.getServiceByName("SL4JService");
        byClassName.warnLog("通过类名获取");
        
        System.out.println();
    }

    /**
     * 场景3: 组合模式 - 广播调用所有实现
     * 适用于需要同时通知多个服务的场景，如：
     * - 同时输出到多个日志系统
     * - 事件广播通知
     * - 责任链模式
     */
    private static void demo3_CompositePattern() {
        System.out.println("【场景3】组合模式 - 广播调用所有实现");
        System.out.println("-".repeat(40));
        
        JavaLogService composite = LoggerService.getCompositeService();
        composite.errorLog("这条消息会被所有实现处理");
        
        System.out.println();
    }

    /**
     * 场景4: 遍历所有实现
     * 当需要对每个实现进行不同处理时使用
     */
    private static void demo4_IterateAll() {
        System.out.println("【场景4】遍历所有实现");
        System.out.println("-".repeat(40));
        
        List<JavaLogService> allServices = LoggerService.getAllServices();
        System.out.println("找到 " + allServices.size() + " 个实现:");
        
        for (int i = 0; i < allServices.size(); i++) {
            JavaLogService service = allServices.get(i);
            System.out.println("  [" + (i + 1) + "] " + service.getClass().getSimpleName());
            service.infoLog("来自第" + (i + 1) + "个实现的消息");
        }
        
        System.out.println();
    }

    /**
     * 场景5: 默认实现兜底
     * 当没有找到任何SPI实现时，使用默认实现保证程序正常运行
     */
    private static void demo5_DefaultFallback() {
        System.out.println("【场景5】默认实现兜底");
        System.out.println("-".repeat(40));
        
        // 获取默认实现
        JavaLogService defaultService = LoggerService.getDefaultService();
        defaultService.infoLog("这是默认实现的输出");
        defaultService.warnLog("当没有SPI实现时会自动使用默认实现");
        
        System.out.println();
    }

    /**
     * 场景6: 可选获取（避免异常）
     * 使用Optional避免服务不存在时抛出异常
     */
    private static void demo6_OptionalGet() {
        System.out.println("【场景6】可选获取（避免异常）");
        System.out.println("-".repeat(40));
        
        // 尝试获取存在的服务
        Optional<JavaLogService> existingService = LoggerService.getServiceByNameOptional("sl4j");
        existingService.ifPresent(service -> service.infoLog("服务存在，正常调用"));
        
        // 尝试获取不存在的服务
        Optional<JavaLogService> nonExisting = LoggerService.getServiceByNameOptional("not-exist");
        if (nonExisting.isEmpty()) {
            System.out.println("服务 'not-exist' 不存在，但不会抛出异常");
        }
        
        // 使用orElse提供备选
        JavaLogService serviceOrDefault = LoggerService.getServiceByNameOptional("not-exist")
                .orElse(LoggerService.getDefaultService());
        serviceOrDefault.infoLog("使用orElse获取备选服务");
        
        System.out.println();
    }

    /**
     * 场景7: 服务发现与诊断
     * 用于调试和运维，查看当前可用的所有服务
     */
    private static void demo7_ServiceDiscovery() {
        System.out.println("【场景7】服务发现与诊断");
        System.out.println("-".repeat(40));
        
        // 检查是否有可用服务
        System.out.println("是否有可用服务: " + LoggerService.hasService());
        System.out.println("可用服务数量: " + LoggerService.getServiceCount());
        
        // 打印所有可用服务的详细信息
        LoggerService.printAvailableServices();
    }
}