package com.example.feed.core.base

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.data.model.FeedItem

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private var debugOverlay: View
    private var tvDebugInfo: TextView

    init {
        // Inflate once so subclasses can flip debug info cheaply per bind.
        debugOverlay = LayoutInflater.from(itemView.context)
            .inflate(R.layout.exposure_debug_overlay, itemView as ViewGroup, false)
        tvDebugInfo = debugOverlay.findViewById(R.id.tv_debug_info)
        itemView.addView(debugOverlay)
    }

    /**
     * Bind the concrete feed card to the holder.
     */
    abstract fun bind(item: FeedItem)

    fun setDebugMode(isDebugMode: Boolean) {
        debugOverlay.visibility = if (isDebugMode) View.VISIBLE else View.GONE
    }

    /**
     * Shows exposure state
     */
    fun setDebugInfo(debugInfo: String) {
        tvDebugInfo.text = debugInfo
    }

    /**
     * Aligns the debug text overlay
     */
    fun setTextGravity(gravity: Int) {
        val params = tvDebugInfo.layoutParams as FrameLayout.LayoutParams
        if (params.gravity != gravity) {
            params.gravity = gravity
            tvDebugInfo.layoutParams = params
        }
    }
}