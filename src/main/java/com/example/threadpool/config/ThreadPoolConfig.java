package com.example.threadpool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置类
 * 创建三种标准线程池: IO密集型、CPU密集型、混合型
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {

    private final ThreadPoolProperties properties;

    public ThreadPoolConfig(ThreadPoolProperties properties) {
        this.properties = properties;
    }

    /**
     * IO密集型线程池
     * 用于文件读写、HTTP请求、数据库操作等IO操作
     */
    @Bean("ioIntensiveExecutor")
    public ThreadPoolTaskExecutor ioIntensiveExecutor() {
        ThreadPoolProperties.Io config = properties.getIo();
        return createExecutor(config, "IO密集型线程池");
    }

    /**
     * CPU密集型线程池
     * 用于复杂计算、数据加密、压缩解压等CPU密集操作
     */
    @Bean("cpuIntensiveExecutor")
    public ThreadPoolTaskExecutor cpuIntensiveExecutor() {
        ThreadPoolProperties.Cpu config = properties.getCpu();
        return createExecutor(config, "CPU密集型线程池");
    }

    /**
     * 混合型线程池
     * 用于既有CPU计算又有IO操作的业务场景
     */
    @Bean("mixedExecutor")
    public ThreadPoolTaskExecutor mixedExecutor() {
        ThreadPoolProperties.Mixed config = properties.getMixed();
        return createExecutor(config, "混合型线程池");
    }

    /**
     * 创建线程池的通用方法 (IO密集型)
     */
    private ThreadPoolTaskExecutor createExecutor(
            ThreadPoolProperties.Io config, String poolName) {
        return createExecutorInternal(config.getCorePoolSize(), config.getMaxPoolSize(),
                config.getQueueCapacity(), config.getKeepAliveSeconds(),
                config.getThreadNamePrefix(), config.getRejectedPolicy(), poolName);
    }

    /**
     * 创建线程池的通用方法 (CPU密集型)
     */
    private ThreadPoolTaskExecutor createExecutor(
            ThreadPoolProperties.Cpu config, String poolName) {
        return createExecutorInternal(config.getCorePoolSize(), config.getMaxPoolSize(),
                config.getQueueCapacity(), config.getKeepAliveSeconds(),
                config.getThreadNamePrefix(), config.getRejectedPolicy(), poolName);
    }

    /**
     * 创建线程池的通用方法 (混合型)
     */
    private ThreadPoolTaskExecutor createExecutor(
            ThreadPoolProperties.Mixed config, String poolName) {
        return createExecutorInternal(config.getCorePoolSize(), config.getMaxPoolSize(),
                config.getQueueCapacity(), config.getKeepAliveSeconds(),
                config.getThreadNamePrefix(), config.getRejectedPolicy(), poolName);
    }

    /**
     * 创建线程池的内部方法
     */
    private ThreadPoolTaskExecutor createExecutorInternal(
            int corePoolSize, int maxPoolSize, int queueCapacity,
            int keepAliveSeconds, String threadNamePrefix,
            String rejectedPolicy, String poolName) {
        ThreadPoolTaskExecutor executor = new VisiableThreadPoolTaskExecutor();

        // 核心配置
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix(threadNamePrefix);

        // 拒绝策略
        executor.setRejectedExecutionHandler(
                createRejectedHandler(rejectedPolicy, poolName)
        );

        // 优雅关闭配置
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        // 初始化线程池
        executor.initialize();

        log.info("{}初始化完成 - 核心线程数:{}, 最大线程数:{}, 队列容量:{}, 拒绝策略:{}",
                poolName, corePoolSize, maxPoolSize,
                queueCapacity, rejectedPolicy);

        return executor;
    }

    /**
     * 创建拒绝策略处理器
     */
    private RejectedExecutionHandler createRejectedHandler(String policy, String poolName) {
        return switch (policy.toLowerCase()) {
            case "abort" -> {
                log.warn("{}使用AbortPolicy拒绝策略(快速失败)", poolName);
                yield new ThreadPoolExecutor.AbortPolicy();
            }
            case "caller-runs" -> {
                log.warn("{}使用CallerRunsPolicy拒绝策略(调用者执行)", poolName);
                yield new ThreadPoolExecutor.CallerRunsPolicy();
            }
            case "discard" -> {
                log.warn("{}使用DiscardPolicy拒绝策略(直接丢弃)", poolName);
                yield new ThreadPoolExecutor.DiscardPolicy();
            }
            case "discard-oldest" -> {
                log.warn("{}使用DiscardOldestPolicy拒绝策略(丢弃最老任务)", poolName);
                yield new ThreadPoolExecutor.DiscardOldestPolicy();
            }
            default -> {
                log.warn("{}使用默认CallerRunsPolicy拒绝策略", poolName);
                yield new ThreadPoolExecutor.CallerRunsPolicy();
            }
        };
    }
}
