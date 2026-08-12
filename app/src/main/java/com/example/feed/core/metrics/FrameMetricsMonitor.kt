package com.example.feed.core.metrics

import android.app.Activity
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import androidx.annotation.RequiresApi

/**
 * 基于 [Window.OnFrameMetricsAvailableListener] 的帧率监控器。
 *
 * 相比手动监听 Choreographer，FrameMetrics 能直接拿到系统统计的
 * 每帧「总耗时」及各阶段耗时（输入处理/动画/布局测量/绘制/GPU 等），数据更权威。
 *
 * 用途：在开启 / 关闭「资源预加载 + 布局预渲染」两种场景下分别采样，
 * 对比列表滚动的卡顿率与 P90/P99 帧耗时，量化性能优化收益。
 *
 * 仅在 API 24（Android 7.0）及以上生效；低版本调用为空操作。
 */
class FrameMetricsMonitor(private val activity: Activity) {

    companion object {
        private const val TAG = "FrameMetricsMonitor"
        private const val NANOS_PER_MS = 1_000_000.0

        /** 卡顿阈值：超过一帧预算（约 16.67ms @60fps）视为卡顿帧 */
        const val JANK_THRESHOLD_MS = 16.67

        /** 冻结帧阈值：超过 700ms 视为冻结帧 */
        const val FROZEN_THRESHOLD_MS = 700.0
    }

    private val calculator = FrameStatsCalculator()
    private var currentLabel: String = "default"
    private var monitoring = false

    private var handlerThread: HandlerThread? = null
    private var handler: Handler? = null

    private val listener: Any? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) buildListener() else null

    @RequiresApi(Build.VERSION_CODES.N)
    private fun buildListener() = Window.OnFrameMetricsAvailableListener { _, frameMetrics, _ ->
        // 只统计完整交付的帧，跳过第一帧等异常帧
        val totalNanos = frameMetrics.getMetric(FrameMetrics.TOTAL_DURATION)
        if (totalNanos > 0) {
            calculator.addFrame(totalNanos / NANOS_PER_MS)
        }
    }

    /**
     * 开始采样。
     * @param label 场景标签，用于报告区分 A/B
     */
    fun start(label: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || monitoring) return
        currentLabel = label
        calculator.clear()

        val thread = HandlerThread("frame-metrics").also { it.start() }
        val h = Handler(thread.looper)
        handlerThread = thread
        handler = h

        @Suppress("UNCHECKED_CAST")
        activity.window.addOnFrameMetricsAvailableListener(
            listener as Window.OnFrameMetricsAvailableListener, h
        )
        monitoring = true
        Log.d(TAG, "start sampling: $label")
    }

    /**
     * 停止采样并返回统计结果；未采样时返回 null。
     */
    fun stop(): FrameStats? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || !monitoring) return null
        monitoring = false

        @Suppress("UNCHECKED_CAST")
        activity.window.removeOnFrameMetricsAvailableListener(
            listener as Window.OnFrameMetricsAvailableListener
        )
        handlerThread?.quitSafely()
        handlerThread = null
        handler = null

        val stats = calculator.build(currentLabel)
        Log.d(TAG, "\n${stats.format()}")
        return stats
    }

    fun isMonitoring(): Boolean = monitoring
}
