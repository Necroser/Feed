package com.example.feed.core.exposure

/**
 * 有效曝光计时器。
 *
 * 负责判定「卡片可见比例达到阈值且持续停留达到时长阈值」的有效曝光事件，
 * 与 ExposureManager 的可见面积计算解耦，是纯逻辑类，便于单元测试。
 *
 * 特性：
 * - 双阈值：可见面积阈值 [areaThreshold] + 停留时长阈值 [durationThresholdMs]；
 * - 去重：每张卡在一个连续可见周期内只上报一次有效曝光，离开可见区后重置；
 * - 支持前后台切换：[pause] / [resume] 保证后台停留时间不计入曝光时长。
 *
 * 用法：外部在每次曝光检测时调用 [update] 传入当前满足面积阈值的 itemId 集合与当前时间戳，
 * 返回本次新达成有效曝光的 itemId 及其累计停留时长。
 *
 * @param areaThreshold 可见面积阈值，取值 0f~1f，默认 0.5f
 * @param durationThresholdMs 停留时长阈值（毫秒），默认 1000ms
 */
class ValidExposureTracker(
    val areaThreshold: Float = DEFAULT_AREA_THRESHOLD,
    val durationThresholdMs: Long = DEFAULT_DURATION_THRESHOLD_MS,
) {

    companion object {
        const val DEFAULT_AREA_THRESHOLD = 0.5f
        const val DEFAULT_DURATION_THRESHOLD_MS = 1000L
    }

    /**
     * 单张卡片的计时记录。
     * @param accumulatedMs 进入本段可见前已累计的停留时长（用于前后台恢复后继续累加）
     * @param segmentStartMs 当前连续可见段的起始时间戳
     * @param reported 本可见周期是否已上报过有效曝光
     */
    private data class Record(
        var accumulatedMs: Long,
        var segmentStartMs: Long,
        var reported: Boolean,
    )

    private val records = mutableMapOf<String, Record>()
    private var paused = false

    /**
     * 更新一次曝光检测结果。
     *
     * @param visibleItemIds 当前满足可见面积阈值的卡片 id 集合
     * @param nowMs 当前时间戳（毫秒），通常传 System.currentTimeMillis()
     * @return 本次新判定为有效曝光的 (itemId, 累计停留时长ms) 列表
     */
    fun update(visibleItemIds: Set<String>, nowMs: Long): List<Pair<String, Long>> {
        // 移除本次不再可见的卡片记录（离开可见区即重置去重状态）
        val iterator = records.keys.iterator()
        while (iterator.hasNext()) {
            if (!visibleItemIds.contains(iterator.next())) {
                iterator.remove()
            }
        }

        if (paused) {
            // 后台状态下只维护可见集合，不推进计时
            for (id in visibleItemIds) {
                records.getOrPut(id) { Record(0L, nowMs, false) }
            }
            return emptyList()
        }

        val result = mutableListOf<Pair<String, Long>>()
        for (id in visibleItemIds) {
            val record = records.getOrPut(id) { Record(0L, nowMs, false) }
            if (record.reported) continue

            val elapsed = record.accumulatedMs + (nowMs - record.segmentStartMs)
            if (elapsed >= durationThresholdMs) {
                record.reported = true
                result.add(id to elapsed)
            }
        }
        return result
    }

    /**
     * 进入后台：冻结所有卡片计时，把当前可见段的时长并入累计值。
     */
    fun pause(nowMs: Long) {
        if (paused) return
        paused = true
        for (record in records.values) {
            record.accumulatedMs += (nowMs - record.segmentStartMs)
        }
    }

    /**
     * 回到前台：以新的时间戳作为可见段起点，继续累加。
     */
    fun resume(nowMs: Long) {
        if (!paused) return
        paused = false
        for (record in records.values) {
            record.segmentStartMs = nowMs
        }
    }

    /**
     * 全量重置（如下拉刷新列表数据变更时）。
     */
    fun reset() {
        records.clear()
    }

    /** 测试用：当前跟踪的卡片数量 */
    fun trackingSize(): Int = records.size

    /** 测试用：指定卡片是否已上报有效曝光 */
    fun isReported(id: String): Boolean = records[id]?.reported == true
}
