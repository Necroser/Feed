package com.example.feed.core.metrics

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * FrameStatsCalculator 帧耗时统计单元测试。
 */
class FrameStatsCalculatorTest {

    @Test
    fun `empty samples produce zero stats`() {
        val stats = FrameStatsCalculator().build("empty")
        assertEquals(0, stats.totalFrames)
        assertEquals(0, stats.jankFrames)
        assertEquals(0.0, stats.p90Ms, 0.0)
    }

    @Test
    fun `jank frames counted by threshold`() {
        val calc = FrameStatsCalculator()
        // 3 帧流畅 + 2 帧卡顿
        listOf(10.0, 12.0, 14.0, 20.0, 33.0).forEach { calc.addFrame(it) }
        val stats = calc.build("mix")
        assertEquals(5, stats.totalFrames)
        assertEquals(2, stats.jankFrames) // 20ms, 33ms > 16.67ms
        assertEquals(33.0, stats.maxMs, 0.0)
    }

    @Test
    fun `frozen frames counted by threshold`() {
        val calc = FrameStatsCalculator()
        listOf(10.0, 800.0, 900.0).forEach { calc.addFrame(it) }
        val stats = calc.build("frozen")
        assertEquals(2, stats.frozenFrames) // 800, 900 > 700ms
    }

    @Test
    fun `percentile is monotonic and within range`() {
        val calc = FrameStatsCalculator()
        (1..100).forEach { calc.addFrame(it.toDouble()) }
        val stats = calc.build("seq")
        // 单调不减
        assert(stats.p50Ms <= stats.p90Ms)
        assert(stats.p90Ms <= stats.p99Ms)
        assert(stats.p99Ms <= stats.maxMs)
        assertEquals(100.0, stats.maxMs, 0.0)
    }

    @Test
    fun `jank rate computed correctly`() {
        val calc = FrameStatsCalculator()
        // 8 流畅 + 2 卡顿 = 20% 卡顿率
        repeat(8) { calc.addFrame(10.0) }
        repeat(2) { calc.addFrame(30.0) }
        val stats = calc.build("rate")
        assertEquals(20.0, stats.jankRate, 0.001)
    }
}
