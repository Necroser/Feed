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
        debugOverlay = LayoutInflater.from(itemView.context)
            .inflate(R.layout.exposure_debug_overlay, itemView as ViewGroup, false)
        tvDebugInfo = debugOverlay.findViewById(R.id.tv_debug_info)
        itemView.addView(debugOverlay)
    }

    abstract fun bind(item: FeedItem)

    fun setDebugMode(isDebugMode: Boolean) {
        debugOverlay.visibility = if (isDebugMode) View.VISIBLE else View.GONE
    }

    fun setDebugInfo(debugInfo: String) {
        tvDebugInfo.text = debugInfo
    }

    fun setTextGravity(gravity: Int) {
        val params = tvDebugInfo.layoutParams as FrameLayout.LayoutParams
        if (params.gravity != gravity) {
            params.gravity = gravity
            tvDebugInfo.layoutParams = params
        }
    }
}