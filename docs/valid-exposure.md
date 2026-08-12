# 有效曝光检测升级

本文档描述在原「露出 / 50% / 完全露出 / 消失」四级即时曝光基础上，新增的 **有效曝光（Valid Exposure）** 能力，使曝光检测从「是否露出」升级为「是否构成一次有业务价值的曝光」，对齐真实信息流的埋点上报诉求。

## 一、背景与问题

原 `ExposureManager` 只判断卡片「是否露出、露出比例」，存在两个与真实业务的差距：

1. **无停留时长维度**：用户飞速划过屏幕，卡片虽然「露出过」，但并未真正被看到。仅凭露出即上报，会产生大量无效曝光，污染埋点数据。
2. **可见比例只算高度**：原实现 `ratio = visibleHeight / viewHeight`，在双列（`GridLayoutManager`）场景下未考虑宽度方向的裁剪，比例偏大、不精确。

## 二、升级目标

**有效曝光** = 可见面积达标 **且** 持续停留时长达标，并满足去重与前后台正确性：

- **双阈值**：可见面积比 ≥ 阈值（默认 50%）**且** 连续停留 ≥ 阈值时长（默认 1000ms）；
- **去重**：每张卡在一个「连续可见周期」内只上报一次有效曝光，离开可见区后重置，再次进入可重新计时；
- **前后台正确性**：App 切到后台期间不累计停留时长，回前台后从新起点继续，避免「锁屏挂机刷曝光」。

## 三、架构设计

将「停留时长判定」抽为独立的纯逻辑类 `ValidExposureTracker`，与负责「可见面积计算」的 `ExposureManager` 解耦：

```
ExposureManager (Android/View 相关)
    │  每次滚动/布局变化
    │  1. 计算每张卡的可见面积比 ratio
    │  2. 收集 ratio ≥ areaThreshold 的 itemId 集合
    ▼
ValidExposureTracker (纯 Kotlin，可单测)
    │  update(visibleIds, now)
    │  基于时长阈值 + 去重 + 前后台状态判定
    ▼
返回本次新达成有效曝光的 (itemId, 停留时长)
    ▼
OnExposeListener.onValidExpose(item, durationMs)
```

解耦收益：核心判定逻辑不依赖 Android 框架，可用普通 JUnit 覆盖全部边界，无需仪器测试。

## 四、核心算法

### 1. 可见面积比（精度修正）

由「只算高度」升级为「面积比」，双列场景更精确：

```kotlin
val totalArea = view.width * view.height
val visibleArea = visibleRect.width() * visibleRect.height()
ratio = (visibleArea / totalArea).coerceIn(0f, 1f)
```

### 2. 停留时长判定（`ValidExposureTracker`）

每张卡维护一条记录：

```kotlin
data class Record(
    var accumulatedMs: Long,   // 进入本可见段前已累计的时长（前后台恢复用）
    var segmentStartMs: Long,  // 当前连续可见段起点
    var reported: Boolean,     // 本可见周期是否已上报
)
```

`update(visibleIds, now)` 逻辑：
1. 移除本次不再可见的记录 → 离开即重置去重；
2. 对每个可见且未上报的卡：`elapsed = accumulatedMs + (now - segmentStartMs)`，若 `elapsed ≥ 阈值` 则标记已上报并加入结果；
3. 后台态（`paused`）只维护可见集合，不推进计时。

### 3. 前后台切换

- `pause(now)`：把当前可见段时长并入 `accumulatedMs`，置 `paused=true`；
- `resume(now)`：以新的 `now` 作为各卡 `segmentStartMs`，置 `paused=false`；
- 由 `ExposureManager.onPause()/onResume()` 转发，`FeedActivity` 在 `onStop/onStart` 调用。

## 五、对外接口

`OnExposeListener` 新增（默认方法，向后兼容）：

```kotlin
fun onValidExpose(item: FeedItem, durationMs: Long) {}
```

`RecyclerView` 扩展新增：

```kotlin
fun RecyclerView.pauseExposure()   // onStop 调用
fun RecyclerView.resumeExposure()  // onStart 调用
```

## 六、测试覆盖

`ValidExposureTrackerTest` 覆盖以下场景（纯 JUnit）：

- 停留不足阈值 → 不上报；
- 停留达标 → 上报一次，继续可见不重复上报（去重）；
- 离开后重新进入 → 可再次上报；
- 后台停留时间不计入时长（前后台正确性）；
- `reset()` 清空全部记录。

## 七、可扩展方向

- 阈值可配置（构造入参 `areaThreshold` / `durationThresholdMs`），不同业务场景可调；
- `durationMs` 已随回调返回，可进一步上报「曝光时长分布」；
- 可扩展「首屏有效曝光」「曝光顺序」等衍生指标。
