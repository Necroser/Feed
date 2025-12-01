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

/**
 * Manager for exposure events
 */
class ExposureManager(val recyclerView: RecyclerView) : RecyclerView.OnScrollListener() {

    companion object {
        const val ON_EXPOSE = 0
        const val ON_HALF_EXPOSE = 1
        const val ON_FULL_EXPOSE = 2
        const val ON_DISAPPEAR = 3
    }

    private val mListeners = mutableListOf<OnExposeListener>()
    private val excludedAdapters: MutableSet<Class<out RecyclerView.Adapter<*>>> = mutableSetOf()

    private val dataObserver = object : RecyclerView.AdapterDataObserver() {
        override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
            triggerDetect()
        }

        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            triggerDetect()
        }
    }

    private val stateCache = mutableMapOf<Int, Int>()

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
            val state = stateCache[pos]
            if (ratio >= 0.99f) {
                if (state == null || state != ON_FULL_EXPOSE) {
                    stateCache[pos] = ON_FULL_EXPOSE
                    doEvent(pos, ON_FULL_EXPOSE)
                }
            } else if (ratio >= 0.5f) {
                if (state == null || state != ON_HALF_EXPOSE) {
                    stateCache[pos] = ON_HALF_EXPOSE
                    doEvent(pos, ON_HALF_EXPOSE)
                }
            } else if (ratio > 0.0f) {
                if (state == null || state != ON_EXPOSE) {
                    stateCache[pos] = ON_EXPOSE
                    doEvent(pos, ON_EXPOSE)
                }
            }
            stateCache[pos]?.let {
                setDebug(pos, itemView, recyclerView, it)
            }
            currentPositions.add(pos)
        }

        // do disappear event
        val disappearedPositions = stateCache.keys - (firstPos..lastPos).toSet()
        for (pos in disappearedPositions) {
            stateCache.remove(pos)
            doEvent(pos, ON_DISAPPEAR)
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

    private fun doEvent(position: Int, event: Int) {
        when (event) {
            ON_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onExpose(position)
                }
            }

            ON_HALF_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onHalfExpose(position)
                }
            }

            ON_FULL_EXPOSE -> {
                for (listener in mListeners) {
                    listener.onFullExpose(position)
                }
            }

            ON_DISAPPEAR -> {
                for (listener in mListeners) {
                    listener.onDisappear(position)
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