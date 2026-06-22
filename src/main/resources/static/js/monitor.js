// 全局变量
let refreshCount = 0;
let autoRefreshInterval = null;
let alerts = [];

// 初始化
document.addEventListener('DOMContentLoaded', function() {
    console.log('线程池监控面板已启动');
    
    // 更新时间
    updateCurrentTime();
    setInterval(updateCurrentTime, 1000);
    
    // 首次加载数据
    loadMetrics();
    
    // 设置自动刷新
    setupAutoRefresh();
    
    // 绑定按钮事件
    document.getElementById('refreshBtn').addEventListener('click', loadMetrics);
});

// 更新当前时间
function updateCurrentTime() {
    const now = new Date();
    const timeStr = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
    document.getElementById('currentTime').textContent = timeStr;
}

// 设置自动刷新
function setupAutoRefresh() {
    const checkbox = document.getElementById('autoRefresh');
    
    checkbox.addEventListener('change', function() {
        if (this.checked) {
            startAutoRefresh();
        } else {
            stopAutoRefresh();
        }
    });
    
    startAutoRefresh();
}

// 开始自动刷新
function startAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
    }
    autoRefreshInterval = setInterval(loadMetrics, 5000);
}

// 停止自动刷新
function stopAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
        autoRefreshInterval = null;
    }
}

// 加载指标数据
async function loadMetrics() {
    try {
        refreshCount++;
        document.getElementById('refreshCount').textContent = refreshCount;
        
        const response = await fetch('/api/thread-pool/metrics');
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        updateDashboard(data);
        
        document.getElementById('lastUpdate').textContent = new Date().toLocaleString('zh-CN');
        
    } catch (error) {
        console.error('获取指标失败:', error);
        showAlert('critical', `获取数据失败: ${error.message}`);
    }
}

// 更新仪表板
function updateDashboard(data) {
    let totalActive = 0;
    let totalTasks = 0;
    let totalCompleted = 0;
    let alertCount = 0;
    
    // 更新IO线程池
    if (data['io-thread-']) {
        const ioData = data['io-thread-'];
        updatePoolMetrics('io', ioData);
        totalActive += ioData.activeCount || 0;
        totalTasks += ioData.taskCount || 0;
        totalCompleted += ioData.completedTaskCount || 0;
        alertCount += checkAlerts('io', ioData);
    }
    
    // 更新CPU线程池
    if (data['cpu-thread-']) {
        const cpuData = data['cpu-thread-'];
        updatePoolMetrics('cpu', cpuData);
        totalActive += cpuData.activeCount || 0;
        totalTasks += cpuData.taskCount || 0;
        totalCompleted += cpuData.completedTaskCount || 0;
        alertCount += checkAlerts('cpu', cpuData);
    }
    
    // 更新混合线程池
    if (data['mixed-thread-']) {
        const mixedData = data['mixed-thread-'];
        updatePoolMetrics('mixed', mixedData);
        totalActive += mixedData.activeCount || 0;
        totalTasks += mixedData.taskCount || 0;
        totalCompleted += mixedData.completedTaskCount || 0;
        alertCount += checkAlerts('mixed', mixedData);
    }
    
    // 更新概览卡片
    document.getElementById('totalActive').textContent = totalActive;
    document.getElementById('totalTasks').textContent = totalTasks;
    document.getElementById('totalCompleted').textContent = totalCompleted;
    document.getElementById('totalAlerts').textContent = alertCount;
    
    // 更新告警数量样式
    const alertsElement = document.getElementById('totalAlerts');
    if (alertCount > 0) {
        alertsElement.style.color = '#f56565';
    } else {
        alertsElement.style.color = '#2d3748';
    }
}

// 更新单个线程池指标
function updatePoolMetrics(prefix, data) {
    const activeCount = data.activeCount || 0;
    const poolSize = data.poolSize || 0;
    const queueSize = data.queueSize || 0;
    const queueRemaining = data.queueRemaining || 0;
    const completedTaskCount = data.completedTaskCount || 0;
    const taskCount = data.taskCount || 0;
    
    // 计算队列总容量
    const queueCapacity = queueSize + queueRemaining;
    
    // 更新活跃度
    document.getElementById(`${prefix}-active-text`).textContent = `${activeCount}/${poolSize}`;
    const activePercent = poolSize > 0 ? (activeCount / poolSize * 100) : 0;
    const activeBar = document.getElementById(`${prefix}-active-bar`);
    activeBar.style.width = `${Math.min(activePercent, 100)}%`;
    updateProgressBarClass(activeBar, activePercent);
    
    // 更新队列使用率
    document.getElementById(`${prefix}-queue-text`).textContent = `${queueSize}/${queueCapacity}`;
    const queuePercent = queueCapacity > 0 ? (queueSize / queueCapacity * 100) : 0;
    const queueBar = document.getElementById(`${prefix}-queue-bar`);
    queueBar.style.width = `${Math.min(queuePercent, 100)}%`;
    updateProgressBarClass(queueBar, queuePercent);
    
    // 更新详细指标
    document.getElementById(`${prefix}-completed`).textContent = formatNumber(completedTaskCount);
    document.getElementById(`${prefix}-total`).textContent = formatNumber(taskCount);
    document.getElementById(`${prefix}-remaining`).textContent = formatNumber(queueRemaining);
}

// 更新进度条样式
function updateProgressBarClass(element, percent) {
    element.classList.remove('warning', 'critical');
    if (percent > 90) {
        element.classList.add('critical');
    } else if (percent > 80) {
        element.classList.add('warning');
    }
}

// 检查并生成告警
function checkAlerts(prefix, data) {
    const poolNames = {
        'io': 'IO密集型线程池',
        'cpu': 'CPU密集型线程池',
        'mixed': '混合型线程池'
    };
    
    let alertCount = 0;
    const poolName = poolNames[prefix];
    const activeCount = data.activeCount || 0;
    const poolSize = data.poolSize || 0;
    const queueSize = data.queueSize || 0;
    const queueRemaining = data.queueRemaining || 0;
    
    // 检查活跃度
    if (poolSize > 0) {
        const activeRatio = activeCount / poolSize;
        if (activeRatio > 0.8) {
            alertCount++;
            showAlert('warning', 
                `${poolName}活跃度超过80%: ${(activeRatio * 100).toFixed(2)}% (${activeCount}/${poolSize})`);
        }
    }
    
    // 检查队列使用率
    const queueCapacity = queueSize + queueRemaining;
    if (queueCapacity > 0) {
        const queueUsage = queueSize / queueCapacity;
        if (queueUsage > 0.8) {
            alertCount++;
            showAlert('warning', 
                `${poolName}队列使用率超过80%: ${(queueUsage * 100).toFixed(2)}% (${queueSize}/${queueCapacity})`);
        }
    }
    
    // 检查队列剩余容量
    if (queueRemaining < 50) {
        alertCount++;
        showAlert('critical', 
            `${poolName}队列剩余容量不足50: ${queueRemaining}, 请立即处理!`);
    }
    
    return alertCount;
}

// 显示告警
function showAlert(level, message) {
    const timestamp = new Date().toLocaleTimeString('zh-CN');
    const alertKey = `${timestamp}-${message}`;
    
    // 避免重复告警
    if (alerts.includes(alertKey)) {
        return;
    }
    
    alerts.push(alertKey);
    
    // 只保留最近10条告警
    if (alerts.length > 10) {
        alerts.shift();
    }
    
    // 更新告警显示
    renderAlerts();
}

// 渲染告警列表
function renderAlerts() {
    const container = document.getElementById('alertsContainer');
    
    if (alerts.length === 0) {
        container.innerHTML = '<div class="no-alerts">暂无告警</div>';
        return;
    }
    
    let html = '';
    alerts.forEach((alert, index) => {
        // 从alert字符串中提取时间和消息
        const parts = alert.split('-');
        const time = parts[0];
        const message = parts.slice(1).join('-');
        
        const level = message.includes('立即处理') ? 'critical' : 'warning';
        const icon = level === 'critical' ? '🚨' : '⚠️';
        
        html += `
            <div class="alert-item alert-${level}">
                <span class="alert-time">${time}</span>
                <span class="alert-message">${icon} ${message}</span>
            </div>
        `;
    });
    
    container.innerHTML = html;
}

// 格式化数字
function formatNumber(num) {
    if (num >= 1000000) {
        return (num / 1000000).toFixed(1) + 'M';
    }
    if (num >= 1000) {
        return (num / 1000).toFixed(1) + 'K';
    }
    return num.toString();
}

// 测试IO线程池
async function testIoPool() {
    try {
        const response = await fetch('/api/test/io');
        const result = await response.text();
        showAlert('warning', '测试请求已发送: ' + result);
    } catch (error) {
        console.error('测试失败:', error);
        showAlert('critical', '测试失败: ' + error.message);
    }
}

// 测试CPU线程池
async function testCpuPool() {
    try {
        const response = await fetch('/api/test/cpu');
        const result = await response.text();
        showAlert('warning', '测试请求已发送: ' + result);
    } catch (error) {
        console.error('测试失败:', error);
        showAlert('critical', '测试失败: ' + error.message);
    }
}

// 测试混合线程池
async function testMixedPool() {
    try {
        const response = await fetch('/api/test/mixed');
        const result = await response.text();
        showAlert('warning', '测试请求已发送: ' + result);
    } catch (error) {
        console.error('测试失败:', error);
        showAlert('critical', '测试失败: ' + error.message);
    }
}

// 测试异步任务
async function testAsync() {
    try {
        const response = await fetch('/api/test/async');
        const result = await response.text();
        showAlert('warning', '测试请求已发送: ' + result);
    } catch (error) {
        console.error('测试失败:', error);
        showAlert('critical', '测试失败: ' + error.message);
    }
}

// 清除告警（可选功能）
function clearAlerts() {
    alerts = [];
    renderAlerts();
}
