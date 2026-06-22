package com.example.threadpool.controller;

import com.example.threadpool.service.ThreadPoolService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 线程池测试接口
 */
@Slf4j
@RestController
@RequestMapping("/api/test")
public class TestController {

    private final ThreadPoolService threadPoolService;

    public TestController(ThreadPoolService threadPoolService) {
        this.threadPoolService = threadPoolService;
    }

    /**
     * 测试IO密集型线程池
     */
    @GetMapping("/io")
    public String testIo() {
        log.info("收到IO任务测试请求");
        threadPoolService.simulateIoOperation();
        return "IO任务已提交，请查看日志";
    }

    /**
     * 测试CPU密集型线程池
     */
    @GetMapping("/cpu")
    public String testCpu() {
        log.info("收到CPU任务测试请求");
        threadPoolService.simulateCpuOperation();
        return "CPU任务已提交，请查看日志";
    }

    /**
     * 测试混合型线程池
     */
    @GetMapping("/mixed")
    public String testMixed() {
        log.info("收到混合任务测试请求");
        threadPoolService.simulateMixedOperation();
        return "混合任务已提交，请查看日志";
    }

    /**
     * 测试异步批量任务
     */
    @GetMapping("/async")
    public String testAsync() {
        log.info("收到异步批量任务测试请求");
        
        List<String> taskNames = Arrays.asList("task1", "task2", "task3", "task4", "task5");
        List<CompletableFuture<String>> futures = threadPoolService.executeBatchTasks(taskNames);
        
        // 等待所有任务完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenRun(() -> {
                    log.info("所有异步任务执行完成");
                    futures.forEach(future -> {
                        try {
                            log.info("任务结果: {}", future.get());
                        } catch (Exception e) {
                            log.error("获取任务结果失败", e);
                        }
                    });
                });
        
        return "批量异步任务已提交，请查看日志";
    }

    /**
     * 使用说明
     */
    @GetMapping("/help")
    public String help() {
        return """
                线程池测试接口使用说明:
                
                1. GET /api/test/io - 测试IO密集型线程池
                2. GET /api/test/cpu - 测试CPU密集型线程池
                3. GET /api/test/mixed - 测试混合型线程池
                4. GET /api/test/async - 测试异步批量任务
                5. GET /api/thread-pool/metrics - 查看所有线程池监控指标
                6. GET /api/thread-pool/metric?name=io-thread- - 查看指定线程池指标
                
                线程池说明:
                - IO密集型: 核心8线程,最大16线程,队列1000
                - CPU密集型: 核心5线程,最大8线程,队列200
                - 混合型: 核心6线程,最大12线程,队列500
                """;
    }
}
