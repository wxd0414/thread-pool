# ThreadPool - 线程池管理与监控系统

## 📋 项目简介

基于Spring Boot的线程池管理项目，提供三种标准线程池配置和完整的监控系统，适用于4核服务器环境。

## 🎯 线程池配置（4核服务器）

### 1. IO密集型线程池 (ioIntensiveExecutor)
- **核心线程数**: 8 (CPU核数 × 2)
- **最大线程数**: 16 (CPU核数 × 4)
- **队列容量**: 1000
- **拒绝策略**: CallerRunsPolicy (调用者执行，保证任务不丢失)
- **适用场景**: 
  - 文件读写操作
  - HTTP网络请求
  - 数据库查询
  - Redis缓存访问

### 2. CPU密集型线程池 (cpuIntensiveExecutor)
- **核心线程数**: 5 (CPU核数 + 1)
- **最大线程数**: 8 (CPU核数 × 1.5)
- **队列容量**: 200
- **拒绝策略**: AbortPolicy (快速失败)
- **适用场景**:
  - 复杂数学计算
  - 数据加密解密
  - 图片/视频处理
  - 压缩解压

### 3. 混合型线程池 (mixedExecutor)
- **核心线程数**: 6 (CPU核数 × 1.5)
- **最大线程数**: 12 (CPU核数 × 3)
- **队列容量**: 500
- **拒绝策略**: CallerRunsPolicy
- **适用场景**:
  - 业务处理流程(计算+存储)
  - 数据分析任务
  - 批量处理作业

## 🚀 快速开始

### 1. 启动项目
```bash
mvn spring-boot:run
```

### 2. 测试接口

查看使用说明：
```bash
GET http://localhost:8080/api/test/help
```

测试IO密集型线程池：
```bash
GET http://localhost:8080/api/test/io
```

测试CPU密集型线程池：
```bash
GET http://localhost:8080/api/test/cpu
```

测试混合型线程池：
```bash
GET http://localhost:8080/api/test/mixed
```

测试异步批量任务：
```bash
GET http://localhost:8080/api/test/async
```

### 3. 监控接口

查看所有线程池指标：
```bash
GET http://localhost:8080/api/thread-pool/metrics
```

查看指定线程池指标：
```bash
GET http://localhost:8080/api/thread-pool/metric?name=io-thread-
```

## 📊 监控系统

### 自动监控
- **监控频率**: 每30秒自动采集一次指标
- **日志输出**: 自动输出到控制台
- **告警机制**:
  - 活跃度 > 80% → 警告
  - 队列使用率 > 80% → 警告
  - 队列剩余 < 50 → 严重告警

### 监控指标
- 活跃线程数
- 线程池大小
- 队列长度
- 队列剩余容量
- 完成任务数
- 总任务数
- 活跃度比率

### 监控示例日志
```
2026-06-22 10:30:00.123 [scheduling-1] INFO  c.e.t.monitor.ThreadPoolMonitor - 
【线程池监控】[io-thread-] | 活跃:5/8, 队列:10/剩余:990, 完成任务:100, 总任务:110
```

## 💡 代码使用示例

### 注入线程池
```java
@Resource(name = "ioIntensiveExecutor")
private ThreadPoolTaskExecutor ioExecutor;

@Resource(name = "cpuIntensiveExecutor")
private ThreadPoolTaskExecutor cpuExecutor;

@Resource(name = "mixedExecutor")
private ThreadPoolTaskExecutor mixedExecutor;
```

### 提交同步任务
```java
// IO任务
threadPoolService.executeIoTask(() -> {
    // 执行IO操作
    readFile("data.txt");
});

// CPU任务
threadPoolService.executeCpuTask(() -> {
    // 执行复杂计算
    calculate();
});
```

### 提交异步任务
```java
CompletableFuture<String> future = threadPoolService.executeAsyncTask("myTask");
future.thenAccept(result -> {
    System.out.println("任务完成: " + result);
});
```

### 批量异步任务
```java
List<String> taskNames = Arrays.asList("task1", "task2", "task3");
List<CompletableFuture<String>> futures = threadPoolService.executeBatchTasks(taskNames);
CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
    .thenRun(() -> {
        // 所有任务完成后的处理
    });
```

## 🔧 配置调整

配置文件位于 `src/main/resources/application.yml`

### 修改线程池参数
```yaml
thread-pool:
  io:
    core-pool-size: 8      # 核心线程数
    max-pool-size: 16      # 最大线程数
    queue-capacity: 1000   # 队列容量
    keep-alive-seconds: 60 # 空闲线程存活时间
    rejected-policy: caller-runs  # 拒绝策略
```

### 可用的拒绝策略
- `caller-runs`: 调用者线程执行（推荐用于重要任务）
- `abort`: 抛出异常（快速失败）
- `discard`: 直接丢弃
- `discard-oldest`: 丢弃最老任务

## 📈 性能调优建议

### 1. 基准测试
在部署前进行压力测试，记录各项指标

### 2. 监控分析
观察30秒监控日志，分析：
- 活跃线程数是否经常接近最大值
- 队列是否经常接近满载
- 是否有任务被拒绝

### 3. 参数调整
根据监控结果逐步调整：
- 如果活跃线程经常满负载 → 增加核心线程数
- 如果队列经常满载 → 增大队列容量或增加线程数
- 如果有任务被拒绝 → 调整拒绝策略或扩容

### 4. 持续监控
生产环境建议接入APM工具（如Prometheus + Grafana）

## ⚠️ 注意事项

1. ✅ **必须设置有界队列**，防止OOM
2. ✅ **合理设置拒绝策略**，保证任务可靠性
3. ✅ **启用优雅关闭**，避免任务丢失
4. ✅ **添加异常处理**，防止线程泄漏
5. ❌ **不要使用Executors创建线程池**
6. ❌ **不要使用无界队列**

## 🛠️ 技术栈

- Spring Boot 3.5.15
- Java 17
- Lombok
- Maven

## 📁 项目结构

```
ThreadPool/
├── src/main/java/com/example/threadpool/
│   ├── config/
│   │   ├── ThreadPoolProperties.java       # 线程池配置属性
│   │   ├── ThreadPoolConfig.java           # 线程池配置类
│   │   └── VisiableThreadPoolTaskExecutor.java  # 可视化线程池
│   ├── monitor/
│   │   └── ThreadPoolMonitor.java          # 线程池监控
│   ├── controller/
│   │   ├── ThreadPoolController.java       # 监控接口
│   │   └── TestController.java             # 测试接口
│   ├── service/
│   │   └── ThreadPoolService.java          # 线程池服务
│   └── ThreadPoolApplication.java          # 启动类
└── src/main/resources/
    └── application.yml                     # 配置文件
```

## 📝 常见问题

### Q: 如何确定当前服务器的CPU核数？
```java
int cores = Runtime.getRuntime().availableProcessors();
```

### Q: 如何适配不同配置的服务器？
根据实际CPU核数重新计算：
- IO密集型: 核心 = 核数×2, 最大 = 核数×4
- CPU密集型: 核心 = 核数+1, 最大 = 核数×1.5
- 混合型: 核心 = 核数×1.5, 最大 = 核数×3

### Q: 监控日志在哪里查看？
默认输出到控制台，生产环境建议配置日志文件输出。

## 📞 联系方式

如有问题，请查看日志或检查配置是否正确。
