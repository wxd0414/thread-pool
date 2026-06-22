package com.example.threadpool.controller;

import com.example.threadpool.monitor.ThreadPoolMonitor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 线程池监控接口
 */
@Slf4j
@RestController
@RequestMapping("/api/thread-pool")
public class ThreadPoolController {

    private final ThreadPoolMonitor threadPoolMonitor;

    public ThreadPoolController(ThreadPoolMonitor threadPoolMonitor) {
        this.threadPoolMonitor = threadPoolMonitor;
    }

    /**
     * 获取所有线程池的监控指标
     */
    @GetMapping("/metrics")
    public Map<String, Object> getAllMetrics() {
        return threadPoolMonitor.getAllMetrics();
    }

    /**
     * 获取指定线程池的监控指标
     * @param name 线程池名称前缀，如: io-thread-, cpu-thread-, mixed-thread-
     */
    @GetMapping("/metric")
    public Map<String, Object> getMetric(@RequestParam String name) {
        return threadPoolMonitor.getMetrics(name);
    }
}
