package com.example.feed.core.exposure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ValidExposureTracker 有效曝光判定单元测试。
 */
class ValidExposureTrackerTest {

    private val tracker = ValidExposureTracker(
        areaThreshold = 0.5f,
        durationThresholdMs = 1000L,
    )

    @Test
    fun `stay less than threshold should not report valid exposure`() {
        // 0ms 进入可见
        assertTrue(tracker.update(setOf("a"), 0L).isEmpty())
        // 停留 500ms，未达 1000ms 阈值
        val result = tracker.update(setOf("a"), 500L)
        assertTrue(result.isEmpty())
        assertFalse(tracker.isReported("a"))
    }

    @Test
    fun `stay over threshold should report valid exposure once`() {
        tracker.update(setOf("a"), 0L)
        // 停留 1000ms 达到阈值，应上报
        val first = tracker.update(setOf("a"), 1000L)
        assertEquals(1, first.size)
        assertEquals("a", first[0].first)
        assertTrue(first[0].second >= 1000L)

        // 继续可见不应再次上报（去重）
        val second = tracker.update(setOf("a"), 2000L)
        assertTrue(second.isEmpty())
    }

    @Test
    fun `leave and re-enter should allow reporting again`() {
        tracker.update(setOf("a"), 0L)
        tracker.update(setOf("a"), 1000L) // 上报
        // 离开可见区
        tracker.update(emptySet(), 1500L)
        assertEquals(0, tracker.trackingSize())
        // 重新进入并停留达标，应再次上报
        tracker.update(setOf("a"), 2000L)
        val again = tracker.update(setOf("a"), 3000L)
        assertEquals(1, again.size)
    }

    @Test
    fun `background time should not count into duration`() {
        tracker.update(setOf("a"), 0L)
        // 停留 500ms 后进入后台
        tracker.pause(500L)
        // 后台停留很久（10s），期间不应推进计时
        val duringBg = tracker.update(setOf("a"), 10_000L)
        assertTrue(duringBg.isEmpty())
        // 回到前台，从新时间点继续
        tracker.resume(10_000L)
        // 前台再停留 400ms（总计 500+400=900ms），仍未达标
        assertTrue(tracker.update(setOf("a"), 10_400L).isEmpty())
        // 再停留 200ms（总计 1100ms），达标上报
        val reported = tracker.update(setOf("a"), 10_600L)
        assertEquals(1, reported.size)
    }

    @Test
    fun `reset should clear all records`() {
        tracker.update(setOf("a", "b"), 0L)
        assertEquals(2, tracker.trackingSize())
        tracker.reset()
        assertEquals(0, tracker.trackingSize())
    }
}
