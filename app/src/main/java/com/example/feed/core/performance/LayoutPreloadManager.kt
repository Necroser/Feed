package com.example.feed.core.performance

import android.content.Context
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.asynclayoutinflater.view.AsyncLayoutInflater
import androidx.core.util.forEach
import java.util.LinkedList

class LayoutPreloadManager(val context: Context) {

    companion object {
        const val THRESHOLD = 5
    }

    private val viewPool = SparseArray<LinkedList<View>>()
    private val inflater = AsyncLayoutInflater(context)

    /**
     * @param context: Activity Context
     * @param layoutId: Id of the layout to preload
     * @param count: Number of views to preload
     * @param parent: Parent view to inflate the views
     */
    fun preload(layoutId: Int, count: Int, parent: ViewGroup) {
        repeat(count) {
            inflater.inflate(layoutId, parent) { view, resid, _ ->
                var list = viewPool[resid]
                if (list == null) {
                    list = LinkedList<View>()
                    viewPool[resid] = list
                }
                list.add(view)
            }
        }
    }

    fun inflate(layoutId: Int, root: ViewGroup, block: View.() -> Unit = {}): View {
        val list = viewPool[layoutId]
        if (list != null && list.isNotEmpty()) {
            return list.poll()!!.apply(block)
        }
        return LayoutInflater.from(context).inflate(layoutId, root, false)
    }

    fun clear() {
        viewPool.clear()
    }

    fun replenish() {
        viewPool.forEach { id, list ->
            if (list.size < THRESHOLD) {
                val parent = list.peek()?.parent
                inflater.inflate(id, parent as ViewGroup?) { view, _, _ ->
                    list.add(view)
                }
            }
        }
    }

}