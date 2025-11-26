package com.example.feed.core.video

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

class VideoAutoPlayManager : RecyclerView.OnScrollListener() {

    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
            playVideo(recyclerView)
        }
    }

    private fun playVideo(recyclerView: RecyclerView) {
        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val firstPos = layoutManager.findFirstVisibleItemPosition()
        val lastPos = layoutManager.findLastVisibleItemPosition()
        if (firstPos == RecyclerView.NO_POSITION || lastPos == RecyclerView.NO_POSITION) {
            return
        }

        var bestPos = -1
        var bestPlayable: VideoPlayable? = null
        var shortest = Int.MAX_VALUE
        val screenCenter = recyclerView.height / 2
        for (pos in firstPos..lastPos) {
            val viewHolder = recyclerView.findViewHolderForLayoutPosition(pos)
            if (viewHolder !is VideoPlayable) {
                continue
            }

            val playerView = viewHolder.getPlayerView()
            val location = IntArray(2)
            playerView.getLocationOnScreen(location)
            val viewCenter = location[1] + playerView.height / 2
            if (abs(screenCenter - viewCenter) < shortest) {
                bestPos = pos
                bestPlayable = viewHolder
                shortest = abs(screenCenter - viewCenter)
            }
        }

        if (bestPlayable != null) {
            if (!bestPlayable.isPlaying()) {
                bestPlayable.play()
            }
            for (pos in firstPos..lastPos) {
                val viewHolder = recyclerView.findViewHolderForLayoutPosition(pos)
                if (viewHolder !is VideoPlayable) {
                    continue
                }
                if (pos != bestPos && viewHolder.isPlaying()) {
                    viewHolder.pause()
                }
            }
        }
    }
}