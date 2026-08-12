# 性能量化：滚动帧率监控与 A/B 对比

本文档描述为 Feed 流引入的 **运行时帧率监控与性能量化** 能力，用于把「资源预加载 + 布局预渲染」的优化效果从定性描述变为**可测量、可对比的量化数据**。

## 一、背景与目标

项目已实现资源预加载（`FeedPreloadManager`）与布局异步预渲染（`LayoutPreloadManager`），但缺少「优化到底带来多少提升」的度量手段。目标：

- 采集列表滚动时的**真实每帧耗时**；
- 计算业界通用的流畅度指标：**卡顿率、冻结帧率、P50/P90/P99 帧耗时**；
- 支持**同设备 A/B 对比**（开启 vs 关闭优化），产出可写入简历/报告的量化结论。

## 二、方案选型

| 方案 | 数据来源 | 精度 | 结论 |
|---|---|---|---|
| `Choreographer.postFrameCallback` | 手动记录相邻帧时间差 | 只能估算总耗时，无法拆解阶段 | 备选 |
| **`Window.OnFrameMetricsAvailableListener`** | 系统统计的 `FrameMetrics` | 直接给出每帧总耗时及各阶段（输入/动画/测量布局/绘制/GPU）耗时，权威 | **采用**（API 24+） |
| Jetpack Macrobenchmark | 独立测试模块跑基准 | 最权威，CI 可用 | 可作为进一步扩展 |

选择 `FrameMetrics`：无需额外测试工程即可在真机运行采样，数据来自系统，比手动计时更准确，且能细分帧内各阶段耗时。

## 三、核心实现

### 1. 分层设计（可测试）

```
FrameMetricsMonitor (Android/Window 相关)
    │  监听 window 每帧 TOTAL_DURATION
    ▼
FrameStatsCalculator (纯 Kotlin，可单测)
    │  累积帧耗时样本 → 计算分位/卡顿/冻结
    ▼
FrameStats (数据类)  →  PerfBenchmark.compare() 生成 A/B 对比
```

把分位数、卡顿率等纯计算逻辑抽到 `FrameStatsCalculator`，可用普通 JUnit 验证，无需真机。

### 2. 指标定义

| 指标 | 定义 |
|---|---|
| 卡顿帧 | 单帧总耗时 > 16.67ms（60fps 的一帧预算） |
| 冻结帧 | 单帧总耗时 > 700ms |
| 卡顿率 | 卡顿帧数 / 总帧数 |
| P50/P90/P99 | 帧耗时的分位值（最近秩法） |

### 3. 采样入口

`FeedActivity` 中 **长按 FAB** 开始/结束一次采样，结果输出到 Logcat（TAG: `FrameMetricsMonitor`）并 Toast 关键指标：

```
长按 FAB → 开始采样 → 正常滚动列表若干秒 → 再次长按 FAB → 结束并打印报告
```

### 4. A/B 对比

`PerfBenchmark.compare(baseline, optimized)` 输出对比表，自动计算各指标相对变化与「优化/劣化」标记：

```
========== 性能优化对比 ==========
指标           | 基线(关闭预加载) | 优化(开启预加载) | 变化
卡顿率(%)      |     X.XX |     X.XX | -XX.X% ↓优化
P90帧耗时(ms)  |     X.XX |     X.XX | -XX.X% ↓优化
...
```

## 四、A/B 测量方法

在同一台真机、同一段滚动操作下分别采样两组数据：

1. **基线组**：临时注释 `FeedActivity.initRecyclerView()` 中的 `enablePreload(...)` 与 `preloadCard(...)` 两处调用，运行并采样，记为 baseline；
2. **优化组**：恢复上述调用，运行并采样，记为 optimized；
3. 调用 `PerfBenchmark.compare(baseline, optimized)` 得到对比结论。

> 建议每组多次采样取均值，滚动速度与时长保持一致，以减少误差。

## 五、如何写进简历（示例句式）

> 「基于 `FrameMetrics` 构建滚动帧率监控与 A/B 对比工具，量化『资源预加载 + 布局预渲染』的优化收益：在同机型同操作下，列表滚动卡顿率由 __% 降至 __%，P90 帧耗时由 __ms 降至 __ms。」

（横线处填入你在真机采样得到的真实数据。）

## 六、测试覆盖

`FrameStatsCalculatorTest` 覆盖：空样本、卡顿帧计数、冻结帧计数、分位数单调性与范围、卡顿率计算。

## 七、可扩展方向

- 拆解 `FrameMetrics` 各阶段耗时，定位瓶颈在测量布局还是绘制；
- 接入 Jetpack `JankStats` 统一低版本兜底；
- 迁移到 Macrobenchmark，纳入 CI 做性能回归卡口。
