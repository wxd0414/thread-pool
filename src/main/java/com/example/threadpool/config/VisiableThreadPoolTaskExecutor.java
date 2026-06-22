package com.example.threadpool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 可视化线程池任务执行器
 * 在任务提交和执行时打印线程池状态信息
 */
@Slf4j
public class VisiableThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {

    private static final String LINE_SEPARATOR = System.lineSeparator();

    /**
     * 显示线程池状态
     */
    private void showThreadPoolInfo(String prefix) {
        ThreadPoolExecutor threadPool = getThreadPoolExecutor();
        if (threadPool == null) {
            return;
        }

        log.info("{}{} | 活跃:{}/{}, 队列:{}/剩余:{}, 完成任务:{}, 总任务:{}",
                prefix,
                getThreadNamePrefix(),
                threadPool.getActiveCount(),
                threadPool.getPoolSize(),
                threadPool.getQueue().size(),
                threadPool.getQueue().remainingCapacity(),
                threadPool.getCompletedTaskCount(),
                threadPool.getTaskCount());
    }

    @Override
    public void execute(Runnable task) {
        showThreadPoolInfo("任务提交 ");
        super.execute(task);
    }

    @Override
    public void execute(Runnable task, long startTimeout) {
        showThreadPoolInfo("任务提交 ");
        super.execute(task, startTimeout);
    }
}
