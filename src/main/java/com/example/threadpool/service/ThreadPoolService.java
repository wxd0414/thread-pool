package com.example.threadpool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 线程池使用示例服务
 * 演示三种线程池的使用场景
 */
@Slf4j
@Service
public class ThreadPoolService {

    @Resource(name = "ioIntensiveExecutor")
    private ThreadPoolTaskExecutor ioExecutor;

    @Resource(name = "cpuIntensiveExecutor")
    private ThreadPoolTaskExecutor cpuExecutor;

    @Resource(name = "mixedExecutor")
    private ThreadPoolTaskExecutor mixedExecutor;

    /**
     * 执行IO密集型任务
     * 适用: 文件读写、HTTP请求、数据库操作等
     */
    public void executeIoTask(Runnable task) {
        ioExecutor.execute(() -> {
            try {
                log.info("开始执行IO任务");
                task.run();
                log.info("IO任务执行完成");
            } catch (Exception e) {
                log.error("IO任务执行异常", e);
            }
        });
    }

    /**
     * 执行CPU密集型任务
     * 适用: 复杂计算、数据加密、压缩解压等
     */
    public void executeCpuTask(Runnable task) {
        cpuExecutor.execute(() -> {
            try {
                log.info("开始执行CPU任务");
                task.run();
                log.info("CPU任务执行完成");
            } catch (Exception e) {
                log.error("CPU任务执行异常", e);
            }
        });
    }

    /**
     * 执行混合型任务
     * 适用: 既有CPU计算又有IO操作的业务
     */
    public void executeMixedTask(Runnable task) {
        mixedExecutor.execute(() -> {
            try {
                log.info("开始执行混合任务");
                task.run();
                log.info("混合任务执行完成");
            } catch (Exception e) {
                log.error("混合任务执行异常", e);
            }
        });
    }

    /**
     * 异步执行任务并获取结果
     */
    public CompletableFuture<String> executeAsyncTask(String taskName) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("异步任务[{}]开始执行", taskName);
            try {
                // 模拟业务处理
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("异步任务被中断", e);
            }
            log.info("异步任务[{}]执行完成", taskName);
            return taskName + "-result";
        }, mixedExecutor);
    }

    /**
     * 批量执行异步任务
     */
    public List<CompletableFuture<String>> executeBatchTasks(List<String> taskNames) {
        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (String taskName : taskNames) {
            futures.add(executeAsyncTask(taskName));
        }
        return futures;
    }

    /**
     * 模拟IO操作
     */
    public void simulateIoOperation() {
        executeIoTask(() -> {
            try {
                // 模拟文件读写、网络请求、数据库操作等IO密集型任务
                Thread.sleep(2000);
                log.info("IO操作完成");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * 模拟CPU密集型计算
     */
    public void simulateCpuOperation() {
        executeCpuTask(() -> {
            // 模拟复杂计算
            long sum = 0;
            for (long i = 0; i < 1_000_000; i++) {
                sum += i;
            }
            log.info("CPU密集型计算完成,结果: {}", sum);
        });
    }

    /**
     * 模拟混合业务场景
     */
    public void simulateMixedOperation() {
        executeMixedTask(() -> {
            try {
                // CPU计算
                long sum = 0;
                for (long i = 0; i < 100_000; i++) {
                    sum += i;
                }
                log.info("CPU计算部分完成");

                // IO操作
                Thread.sleep(500);
                log.info("IO操作部分完成");

                // 更多计算
                sum *= 2;
                log.info("混合业务完成,最终结果: {}", sum);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
