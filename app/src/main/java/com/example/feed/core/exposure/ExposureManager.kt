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

class ExposureManager : RecyclerView.OnScrollListener() {
    /**
     * Manager for exposure events
     */

    companion object {
        const val ON_EXPOSE = 0
        const val ON_HALF_EXPOSE = 1
        const val ON_FULL_EXPOSE = 2
        const val ON_DISAPPEAR = 3
    }

    private val mListeners = mutableListOf<OnExposeListener>()
    private val excludedAdapters: MutableSet<Class<out RecyclerView.Adapter<*>>> = mutableSetOf()


    private val stateCache = mutableMapOf<Int, MutableSet<Int>>()
    private var lastVisiblePositions = mutableSetOf<Int>()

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
        lastVisiblePositions.clear()
    }

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        detectExposure(recyclerView)
    }

    private fun detectExposure(recyclerView: RecyclerView) {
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
            currentPositions.add(pos)
            val itemView = layoutManager.findViewByPosition(pos) ?: continue
            val events = stateCache.getOrPut(pos) { mutableSetOf() }
            val ratio = calcVisibleRatio(itemView)
            if (ratio >= 0.99f && !events.contains(ON_FULL_EXPOSE)) {
                events.add(ON_FULL_EXPOSE)
                doEvent(pos, ON_FULL_EXPOSE)
            }
            if (ratio >= 0.5f && !events.contains(ON_HALF_EXPOSE)) {
                events.add(ON_HALF_EXPOSE)
                doEvent(pos, ON_HALF_EXPOSE)
            }
            if (ratio >= 0.0f && !events.contains(ON_EXPOSE)) {
                events.add(ON_EXPOSE)
                doEvent(pos, ON_EXPOSE)
            }
            setDebug(itemView, recyclerView, events)
        }

        // do disappear event
        val disappearedPositions = lastVisiblePositions - currentPositions
        for (pos in disappearedPositions) {
            stateCache.remove(pos)
            doEvent(pos, ON_DISAPPEAR)
        }
        lastVisiblePositions.clear()
        lastVisiblePositions.addAll(currentPositions)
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

    private fun setDebug(itemView: View, recyclerView: RecyclerView, events: Set<Int>) {
        val viewTop = itemView.top
        val viewBottom = itemView.bottom
        val parentHeight = recyclerView.height
        var gravity = Gravity.CENTER
        if (viewTop < 0) {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        } else if (viewBottom > parentHeight) {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }
        val viewHolder = recyclerView.findContainingViewHolder(itemView) as BaseViewHolder
        if (events.contains(ON_FULL_EXPOSE)) {
            viewHolder.setDebugInfo("Fully Exposed")
        } else if (events.contains(ON_HALF_EXPOSE)) {
            viewHolder.setDebugInfo("Half Exposed")
        } else if (events.contains(ON_EXPOSE)) {
            viewHolder.setDebugInfo("Exposed")
        }
        viewHolder.setTextGravity(gravity)
    }
}