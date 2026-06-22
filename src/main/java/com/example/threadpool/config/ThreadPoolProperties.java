package com.example.threadpool.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 线程池配置属性类
 * 适用于4核服务器的标准配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "thread-pool")
public class ThreadPoolProperties {

    /**
     * IO密集型线程池配置
     * 适用场景: 文件读写、HTTP请求、数据库操作等
     * 计算公式: 核心线程数 = CPU核数 × 2 = 4 × 2 = 8
     */
    private Io io = new Io();

    /**
     * CPU密集型线程池配置
     * 适用场景: 复杂计算、数据加密、压缩解压等
     * 计算公式: 核心线程数 = CPU核数 + 1 = 4 + 1 = 5
     */
    private Cpu cpu = new Cpu();

    /**
     * 混合型线程池配置
     * 适用场景: 既有CPU计算又有IO操作的业务
     * 计算公式: 核心线程数 = CPU核数 × 1.5 = 4 × 1.5 = 6
     */
    private Mixed mixed = new Mixed();

    @Data
    public static class Io {
        /** 核心线程数: CPU核数 × 2 */
        private int corePoolSize = 8;
        /** 最大线程数: CPU核数 × 4 */
        private int maxPoolSize = 16;
        /** 任务队列容量(有界队列) */
        private int queueCapacity = 1000;
        /** 空闲线程存活时间(秒) */
        private int keepAliveSeconds = 60;
        /** 线程名称前缀 */
        private String threadNamePrefix = "io-thread-";
        /** 拒绝策略: caller-runs/abort/discard/discard-oldest */
        private String rejectedPolicy = "caller-runs";
    }

    @Data
    public static class Cpu {
        /** 核心线程数: CPU核数 + 1 */
        private int corePoolSize = 5;
        /** 最大线程数: CPU核数 × 1.5 */
        private int maxPoolSize = 8;
        /** 任务队列容量(有界队列) */
        private int queueCapacity = 200;
        /** 空闲线程存活时间(秒) */
        private int keepAliveSeconds = 30;
        /** 线程名称前缀 */
        private String threadNamePrefix = "cpu-thread-";
        /** 拒绝策略 */
        private String rejectedPolicy = "abort";
    }

    @Data
    public static class Mixed {
        /** 核心线程数: CPU核数 × 1.5 */
        private int corePoolSize = 6;
        /** 最大线程数: CPU核数 × 3 */
        private int maxPoolSize = 12;
        /** 任务队列容量(有界队列) */
        private int queueCapacity = 500;
        /** 空闲线程存活时间(秒) */
        private int keepAliveSeconds = 60;
        /** 线程名称前缀 */
        private String threadNamePrefix = "mixed-thread-";
        /** 拒绝策略 */
        private String rejectedPolicy = "caller-runs";
    }
}
