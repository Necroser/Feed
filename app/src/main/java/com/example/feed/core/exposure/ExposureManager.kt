package com.example.feed.core.exposure

import android.graphics.Rect
import android.view.Gravity
import android.view.View
import androidx.core.util.component1
import androidx.core.util.component2
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

/**
 * Manager for exposure events
 */
class ExposureManager(
    val recyclerView: RecyclerView,
    private val itemFetcher: (Int) -> FeedItem
) : RecyclerView.OnScrollListener() {

    companion object {
        const val ON_EXPOSE = 0
        const val ON_HALF_EXPOSE = 1
        const val ON_FULL_EXPOSE = 2
        const val ON_DISAPPEAR = 3
    }

    private val mListeners = mutableListOf<OnExposeListener>()
    private val excludedAdapters: MutableSet<Class<out RecyclerView.Adapter<*>>> = mutableSetOf()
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

    fun excludeAdapter(adapterClass: Class<out RecyclerView.Adapter<*>>) {
        excludedAdapters.add(adapterClass)
    }

    fun resetState() {
        stateCache.clear()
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
        for (pos in firstPos..lastPos) {
            if (!shouldTrack(pos, recyclerView)) {
                continue
            }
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
            stateCache[item.id]?.let {
                setDebug(pos, itemView, recyclerView, it)
            }
            currentPositions.add(pos)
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

    private fun shouldTrack(pos: Int, recyclerView: RecyclerView): Boolean {
        val concat = recyclerView.adapter as? ConcatAdapter ?: return true
        val (adapter, _) = concat.getWrappedAdapterAndPosition(pos)
        return excludedAdapters.none { it.isInstance(adapter) }
    }

    private fun calcVisibleRatio(view: View): Float {
        val visibleRect = Rect()
        if (!view.getGlobalVisibleRect(visibleRect) || view.height == 0) {
            return 0f
        }
        return visibleRect.height().toFloat() / view.height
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