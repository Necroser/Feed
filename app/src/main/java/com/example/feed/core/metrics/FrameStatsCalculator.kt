package com.example.feed.core.metrics

import kotlin.math.ceil

/**
 * 帧耗时统计计算器（纯逻辑，便于单元测试）。
 *
 * 累积每帧的总耗时（毫秒），可随时基于当前样本生成 [FrameStats]。
 */
class FrameStatsCalculator {

    private val frameDurationsMs = mutableListOf<Double>()

    /** 记录一帧的总耗时（毫秒） */
    fun addFrame(durationMs: Double) {
        frameDurationsMs.add(durationMs)
    }

    fun frameCount(): Int = frameDurationsMs.size

    fun clear() {
        frameDurationsMs.clear()
    }

    /**
     * 生成统计结果。
     */
    fun build(
        label: String,
        jankThresholdMs: Double = FrameMetricsMonitor.JANK_THRESHOLD_MS,
        frozenThresholdMs: Double = FrameMetricsMonitor.FROZEN_THRESHOLD_MS,
    ): FrameStats {
        if (frameDurationsMs.isEmpty()) {
            return FrameStats(label, 0, 0, 0, 0.0, 0.0, 0.0, 0.0)
        }
        val sorted = frameDurationsMs.sorted()
        val jank = sorted.count { it > jankThresholdMs }
        val frozen = sorted.count { it > frozenThresholdMs }
        return FrameStats(
            label = label,
            totalFrames = sorted.size,
            jankFrames = jank,
            frozenFrames = frozen,
            p50Ms = percentile(sorted, 50.0),
            p90Ms = percentile(sorted, 90.0),
            p99Ms = percentile(sorted, 99.0),
            maxMs = sorted.last(),
        )
    }

    /**
     * 计算分位值（最近秩法）。sorted 必须为升序且非空。
     */
    private fun percentile(sorted: List<Double>, p: Double): Double {
        if (sorted.size == 1) return sorted[0]
        val rank = ceil(p / 100.0 * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }
}
