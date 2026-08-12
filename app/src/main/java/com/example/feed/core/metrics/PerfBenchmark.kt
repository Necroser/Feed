package com.example.feed.core.metrics

/**
 * 性能 A/B 对比工具。
 *
 * 收集「基线（如关闭预加载）」与「优化后（如开启预加载）」两次采样，
 * 计算关键指标的相对变化，产出可直接写入简历/报告的量化结论。
 */
object PerfBenchmark {

    /**
     * 生成两次采样的对比报告。
     *
     * @param baseline 基线场景统计（如：关闭预加载 + 预渲染）
     * @param optimized 优化场景统计（如：开启预加载 + 预渲染）
     */
    fun compare(baseline: FrameStats, optimized: FrameStats): String = buildString {
        appendLine("========== 性能优化对比 ==========")
        appendLine("指标           | 基线(${baseline.label}) | 优化(${optimized.label}) | 变化")
        appendLine(row("卡顿率(%)", baseline.jankRate, optimized.jankRate, lowerIsBetter = true))
        appendLine(row("P50帧耗时(ms)", baseline.p50Ms, optimized.p50Ms, lowerIsBetter = true))
        appendLine(row("P90帧耗时(ms)", baseline.p90Ms, optimized.p90Ms, lowerIsBetter = true))
        appendLine(row("P99帧耗时(ms)", baseline.p99Ms, optimized.p99Ms, lowerIsBetter = true))
        appendLine(row("最大帧耗时(ms)", baseline.maxMs, optimized.maxMs, lowerIsBetter = true))
        append("=================================")
    }

    private fun row(name: String, base: Double, opt: Double, lowerIsBetter: Boolean): String {
        val delta = if (base == 0.0) 0.0 else (opt - base) / base * 100.0
        val improved = if (lowerIsBetter) delta < 0 else delta > 0
        val sign = if (delta >= 0) "+" else ""
        val mark = if (improved) "↓优化" else "↑劣化"
        return "%-14s | %8.2f | %8.2f | %s%.1f%% %s".format(name, base, opt, sign, delta, mark)
    }
}
