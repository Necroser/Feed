package com.example.feed.core.metrics

/**
 * 一次性能采样会话的统计结果。
 *
 * @param label 场景标签（如 "预加载开启"/"预加载关闭"），便于 A/B 对比
 * @param totalFrames 采样期间的总帧数
 * @param jankFrames 卡顿帧数（单帧总耗时超过 [FrameMetricsMonitor.JANK_THRESHOLD_MS]）
 * @param frozenFrames 冻结帧数（单帧总耗时超过 [FrameMetricsMonitor.FROZEN_THRESHOLD_MS]）
 * @param p50Ms 帧耗时中位数
 * @param p90Ms 帧耗时 P90
 * @param p99Ms 帧耗时 P99
 * @param maxMs 最大单帧耗时
 */
data class FrameStats(
    val label: String,
    val totalFrames: Int,
    val jankFrames: Int,
    val frozenFrames: Int,
    val p50Ms: Double,
    val p90Ms: Double,
    val p99Ms: Double,
    val maxMs: Double,
) {
    /** 卡顿率（%） */
    val jankRate: Double
        get() = if (totalFrames == 0) 0.0 else jankFrames * 100.0 / totalFrames

    /** 冻结帧率（%） */
    val frozenRate: Double
        get() = if (totalFrames == 0) 0.0 else frozenFrames * 100.0 / totalFrames

    fun format(): String = buildString {
        appendLine("===== 性能采样报告: $label =====")
        appendLine("总帧数        : $totalFrames")
        appendLine("卡顿帧(>16ms) : $jankFrames  (${"%.2f".format(jankRate)}%)")
        appendLine("冻结帧(>700ms): $frozenFrames  (${"%.2f".format(frozenRate)}%)")
        appendLine("P50 帧耗时    : ${"%.2f".format(p50Ms)} ms")
        appendLine("P90 帧耗时    : ${"%.2f".format(p90Ms)} ms")
        appendLine("P99 帧耗时    : ${"%.2f".format(p99Ms)} ms")
        appendLine("最大帧耗时    : ${"%.2f".format(maxMs)} ms")
        append("================================")
    }
}
