package com.example.feed.core.exposure

import android.graphics.Rect
import android.view.Gravity
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

/**
 * Manager for exposure events
 */
class ExposureManager(
    val recyclerView: RecyclerView,
    private val itemFetcher: (Int) -> FeedItem,
    private val validExposureTracker: ValidExposureTracker = ValidExposureTracker(),
) : RecyclerView.OnScrollListener() {

    companion object {
        const val ON_EXPOSE = 0
        const val ON_HALF_EXPOSE = 1
        const val ON_FULL_EXPOSE = 2
        const val ON_DISAPPEAR = 3
    }

    private val mListeners = mutableListOf<OnExposeListener>()
    private var lastPositions = setOf<Int>()

    private val dataObserver = object : RecyclerView.AdapterDataObserver() {
        override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
            triggerDetect()
        }

        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            triggerDetect()
        }
    }

    private val stateCache = mutableMapOf<String, Int>()

    fun attach() {
        recyclerView.addOnScrollListener(this)
        recyclerView.adapter?.registerAdapterDataObserver(dataObserver)
    }

    fun addOnExposeListener(listener: OnExposeListener) {
        mListeners.add(listener)
    }

    fun removeOnExposeListener(listener: OnExposeListener) {
        mListeners.remove(listener)
    }

    fun clearOnExposeListener() {
        mListeners.clear()
    }

    fun resetState() {
        stateCache.clear()
        validExposureTracker.reset()
    }

    /**
     * 页面进入后台时调用，暂停有效曝光计时，避免后台时间被计入停留时长。
     */
    fun onPause() {
        validExposureTracker.pause(System.currentTimeMillis())
    }

    /**
     * 页面回到前台时调用，恢复有效曝光计时并立即重新检测一次。
     */
    fun onResume() {
        validExposureTracker.resume(System.currentTimeMillis())
        triggerDetect()
    }

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        triggerDetect()
    }

    private fun triggerDetect() {
        recyclerView.post {
            detectExposure()
        }
    }

    private fun detectExposure() {
        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val firstPos = layoutManager.findFirstVisibleItemPosition()
        val lastPos = layoutManager.findLastVisibleItemPosition()

        if (firstPos == RecyclerView.NO_POSITION || lastPos == RecyclerView.NO_POSITION) {
            return
        }

        // do expose event
        val currentPositions = mutableSetOf<Int>()
        // 满足有效曝光面积阈值的卡片集合，交给 ValidExposureTracker 判定停留时长
        val validAreaItemIds = mutableSetOf<String>()
        for (pos in firstPos..lastPos) {
            val itemView = layoutManager.findViewByPosition(pos) ?: continue
            val ratio = calcVisibleRatio(itemView)
            val item = itemFetcher(pos)
            val state = stateCache[item.id]
            if (ratio >= 0.99f) {
                if (state == null || state != ON_FULL_EXPOSE) {
                    stateCache[item.id] = ON_FULL_EXPOSE
                    doEvent(item, ON_FULL_EXPOSE)
                }
            } else if (ratio >= 0.5f) {
                if (state == null || state != ON_HALF_EXPOSE) {
                    stateCache[item.id] = ON_HALF_EXPOSE
                    doEvent(item, ON_HALF_EXPOSE)
                }
            } else if (ratio > 0.0f) {
                if (state == null || state != ON_EXPOSE) {
                    stateCache[item.id] = ON_EXPOSE
                    doEvent(item, ON_EXPOSE)
                }
            }
            if (ratio >= validExposureTracker.areaThreshold) {
                validAreaItemIds.add(item.id)
            }
            stateCache[item.id]?.let {
                setDebug(pos, itemView, recyclerView, it)
            }
            currentPositions.add(pos)
        }

        // 有效曝光判定（面积达标 + 停留时长达标 + 去重）
        val validExposures = validExposureTracker.update(validAreaItemIds, System.currentTimeMillis())
        for ((id, duration) in validExposures) {
            val pos = currentPositions.firstOrNull { itemFetcher(it).id == id } ?: continue
            val item = itemFetcher(pos)
            for (listener in mListeners) {
                listener.onValidExpose(item, duration)
            }
        }

        // do disappear event
        val disappearedPositions = lastPositions - currentPositions
        lastPositions = currentPositions
        for (pos in disappearedPositions) {
            val item = itemFetcher(pos)
            stateCache.remove(item.id)
            doEvent(item, ON_DISAPPEAR)
        }
    }

    /**
     * 计算卡片可见面积比 = 可见区域面积 / 卡片总面积。
     * 相比只计算高度，同时考虑宽度，双列（GridLayoutManager）场景下更精确。
     */
    private fun calcVisibleRatio(view: View): Float {
        val visibleRect = Rect()
        val totalArea = view.width.toLong() * view.height.toLong()
        if (!view.getGlobalVisibleRect(visibleRect) || totalArea == 0L) {
            return 0f
        }
        val visibleArea = visibleRect.width().toLong() * visibleRect.height().toLong()
        return (visibleArea.toFloat() / totalArea).coerceIn(0f, 1f)
    }

    private fun doEvent(item: FeedItem, event: Int) {
        when (event) {
            ON_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onExpose(item)
                }
            }

            ON_HALF_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onHalfExpose(item)
                }
            }

            ON_FULL_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onFullExpose(item)
                }
            }

            ON_DISAPPEAR -> {
                for (listener in mListeners) {
                    listener.onDisappear(item)
                }
            }
        }
    }

    private fun setDebug(pos: Int, itemView: View, recyclerView: RecyclerView, event: Int) {
        val viewTop = itemView.top
        val viewBottom = itemView.bottom
        val parentHeight = recyclerView.height
        var gravity = Gravity.CENTER
        if (viewTop < 0) {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        } else if (viewBottom > parentHeight) {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }
        val viewHolder = recyclerView.findContainingViewHolder(itemView)
        if (viewHolder !is BaseViewHolder) return
        when (event) {
            ON_FULL_EXPOSE -> {
                viewHolder.setDebugInfo("${pos}: Fully Exposed")
            }
            ON_HALF_EXPOSE -> {
                viewHolder.setDebugInfo("${pos}: Half Exposed")
            }
            ON_EXPOSE -> {
                viewHolder.setDebugInfo("${pos}: Exposed")
            }
        }
        viewHolder.setTextGravity(gravity)
    }
}
