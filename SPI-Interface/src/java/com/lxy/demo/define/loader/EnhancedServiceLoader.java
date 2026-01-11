package com.lxy.demo.define.loader;

import com.lxy.demo.define.annotation.Priority;
import com.lxy.demo.define.annotation.ServiceName;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 增强的SPI服务加载器
 * 提供以下增强功能：
 * 1. 优先级排序 - 根据@Priority注解排序
 * 2. 按名称获取 - 根据@ServiceName注解获取特定实现
 * 3. 缓存机制 - 避免重复加载
 * 4. 默认实现 - 支持设置默认实现
 * 5. 组合模式 - 支持获取所有实现并依次调用
 *
 * @param <T> 服务接口类型
 */
public class EnhancedServiceLoader<T> {

    // 服务缓存，避免重复加载
    private static final Map<Class<?>, EnhancedServiceLoader<?>> LOADER_CACHE = new ConcurrentHashMap<>();

    private final Class<T> serviceType;
    private final List<T> services;
    private final Map<String, T> namedServices;
    private T defaultService;

    private EnhancedServiceLoader(Class<T> serviceType) {
        this.serviceType = serviceType;
        this.services = new ArrayList<>();
        this.namedServices = new HashMap<>();
        loadServices();
    }

    /**
     * 获取服务加载器实例（带缓存）
     */
    @SuppressWarnings("unchecked")
    public static <T> EnhancedServiceLoader<T> getLoader(Class<T> serviceType) {
        return (EnhancedServiceLoader<T>) LOADER_CACHE.computeIfAbsent(
                serviceType,
                k -> new EnhancedServiceLoader<>(serviceType)
        );
    }

    /**
     * 加载所有SPI实现
     */
    private void loadServices() {
        ServiceLoader<T> loader = ServiceLoader.load(serviceType);
        List<T> tempList = new ArrayList<>();
        loader.forEach(tempList::add);

        // 按优先级排序（数值越小优先级越高）
        tempList.sort((s1, s2) -> {
            int p1 = getPriority(s1);
            int p2 = getPriority(s2);
            return Integer.compare(p1, p2);
        });

        services.addAll(tempList);

        // 构建名称映射
        for (T service : services) {
            String name = getServiceName(service);
            if (name != null) {
                namedServices.put(name, service);
            }
            // 同时用类名作为key
            namedServices.put(service.getClass().getSimpleName(), service);
        }
    }

    /**
     * 获取服务优先级
     */
    private int getPriority(T service) {
        Priority priority = service.getClass().getAnnotation(Priority.class);
        return priority != null ? priority.value() : 0;
    }

    /**
     * 获取服务名称
     */
    private String getServiceName(T service) {
        ServiceName serviceName = service.getClass().getAnnotation(ServiceName.class);
        return serviceName != null ? serviceName.value() : null;
    }

    /**
     * 设置默认实现
     */
    public EnhancedServiceLoader<T> setDefault(T defaultService) {
        this.defaultService = defaultService;
        return this;
    }

    /**
     * 获取优先级最高的服务实现
     * 如果没有找到任何实现，返回默认实现
     */
    public T getFirst() {
        if (services.isEmpty()) {
            if (defaultService != null) {
                return defaultService;
            }
            throw new RuntimeException("No " + serviceType.getName() + " implementation found");
        }
        return services.get(0);
    }

    /**
     * 获取优先级最高的服务实现（可选）
     */
    public Optional<T> getFirstOptional() {
        if (services.isEmpty()) {
            return Optional.ofNullable(defaultService);
        }
        return Optional.of(services.get(0));
    }

    /**
     * 按名称获取服务实现
     */
    public T getByName(String name) {
        T service = namedServices.get(name);
        if (service == null) {
            throw new RuntimeException("No " + serviceType.getName() + " implementation found with name: " + name);
        }
        return service;
    }

    /**
     * 按名称获取服务实现（可选）
     */
    public Optional<T> getByNameOptional(String name) {
        return Optional.ofNullable(namedServices.get(name));
    }

    /**
     * 获取所有服务实现（按优先级排序）
     */
    public List<T> getAll() {
        return Collections.unmodifiableList(services);
    }

    /**
     * 获取所有服务名称
     */
    public Set<String> getAllNames() {
        return Collections.unmodifiableSet(namedServices.keySet());
    }

    /**
     * 检查是否有可用的服务实现
     */
    public boolean hasService() {
        return !services.isEmpty() || defaultService != null;
    }

    /**
     * 获取服务数量
     */
    public int size() {
        return services.size();
    }

    /**
     * 重新加载服务（清除缓存）
     */
    public void reload() {
        services.clear();
        namedServices.clear();
        loadServices();
    }

    /**
     * 清除所有缓存
     */
    public static void clearCache() {
        LOADER_CACHE.clear();
    }
}
