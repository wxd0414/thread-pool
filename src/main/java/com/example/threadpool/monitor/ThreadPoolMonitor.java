package com.example.threadpool.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池监控组件
 * 定期采集线程池指标并输出告警信息
 */
@Slf4j
@Component
public class ThreadPoolMonitor {

    private final List<ThreadPoolTaskExecutor> executors;
    private final Map<String, ThreadPoolTaskExecutor> executorMap = new HashMap<>();

    public ThreadPoolMonitor(List<ThreadPoolTaskExecutor> executors) {
        this.executors = executors;
    }

    @PostConstruct
    public void init() {
        for (ThreadPoolTaskExecutor executor : executors) {
            String name = executor.getThreadNamePrefix();
            executorMap.put(name, executor);
        }
        log.info("线程池监控初始化完成,共{}个线程池", executorMap.size());
    }

    /**
     * 每30秒监控一次所有线程池状态
     */
    @Scheduled(fixedRate = 30000)
    public void monitor() {
        executorMap.forEach((name, executor) -> {
            ThreadPoolExecutor threadPool = executor.getThreadPoolExecutor();
            if (threadPool != null) {
                int activeCount = threadPool.getActiveCount();
                int poolSize = threadPool.getPoolSize();
                int queueSize = threadPool.getQueue().size();
                int queueRemaining = threadPool.getQueue().remainingCapacity();
                long completedTaskCount = threadPool.getCompletedTaskCount();
                long taskCount = threadPool.getTaskCount();

                log.info("【线程池监控】[{}] | 活跃:{}/{}, 队列:{}/剩余:{}, 完成任务:{}, 总任务:{}",
                        name, activeCount, poolSize, queueSize, queueRemaining,
                        completedTaskCount, taskCount);

                // 活跃度告警
                double activeRatio = poolSize > 0 ? (double) activeCount / poolSize : 0;
                if (activeRatio > 0.8) {
                    log.warn("⚠️ 线程池[{}]活跃度超过80%: {}%", name, String.format("%.2f", activeRatio * 100));
                }

                // 队列使用率告警
                int totalCapacity = queueSize + queueRemaining;
                double queueUsage = totalCapacity > 0 ? (double) queueSize / totalCapacity : 0;
                if (queueUsage > 0.8) {
                    log.warn("⚠️ 线程池[{}]队列使用率超过80%: {}%", name, String.format("%.2f", queueUsage * 100));
                }

                // 队列接近满载告警
                if (queueRemaining < 50) {
                    log.error("🚨 线程池[{}]队列剩余容量不足50: {}, 请立即处理!", name, queueRemaining);
                }
            }
        });
    }

    /**
     * 获取指定线程池的监控指标
     */
    public Map<String, Object> getMetrics(String name) {
        ThreadPoolTaskExecutor executor = executorMap.get(name);
        if (executor == null) {
            return Map.of();
        }

        ThreadPoolExecutor threadPool = executor.getThreadPoolExecutor();
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("threadPoolName", name);
        metrics.put("activeCount", threadPool.getActiveCount());
        metrics.put("poolSize", threadPool.getPoolSize());
        metrics.put("queueSize", threadPool.getQueue().size());
        metrics.put("queueRemaining", threadPool.getQueue().remainingCapacity());
        metrics.put("completedTaskCount", threadPool.getCompletedTaskCount());
        metrics.put("taskCount", threadPool.getTaskCount());
        metrics.put("activeRatio", threadPool.getPoolSize() > 0 ? 
                (double) threadPool.getActiveCount() / threadPool.getPoolSize() : 0);

        return metrics;
    }

    /**
     * 获取所有线程池的监控指标
     */
    public Map<String, Object> getAllMetrics() {
        Map<String, Object> allMetrics = new HashMap<>();
        executorMap.forEach((name, executor) -> {
            allMetrics.put(name, getMetrics(name));
        });
        return allMetrics;
    }
}
