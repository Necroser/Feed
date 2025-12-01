package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.VideoView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.core.performance.LayoutPreloadManager
import com.example.feed.core.performance.inflate
import com.example.feed.core.video.VideoDownloader
import com.example.feed.core.video.VideoPlayable
import com.example.feed.data.model.FeedItem

class VideoCardViewHolder(itemView: View) : BaseViewHolder(itemView), VideoPlayable {

    companion object {
        fun create(parent: ViewGroup, recyclerView: RecyclerView?): VideoCardViewHolder {
            var view: View? = null
            if (recyclerView != null) {
                view = recyclerView.inflate(R.layout.item_feed_video, parent)
            }
            view = view ?: LayoutInflater.from(parent.context)
                .inflate(R.layout.item_feed_video, parent, false)
            return VideoCardViewHolder(view)
        }
    }

    private val tvTitle = itemView.findViewById<TextView>(R.id.tv_video_title)
    private val tvDescription = itemView.findViewById<TextView>(R.id.tv_video_description)
    private val player = itemView.findViewById<VideoView>(R.id.video_player)

    override fun bind(item: FeedItem) {
        tvTitle.text = item.title
        tvDescription.text = item.content
        item.videoUrl?.let { url ->
            if (VideoDownloader.isCached(url)) {
                player.setVideoPath(VideoDownloader.getCacheFile(url).path)
            } else {
                player.setVideoURI(item.videoUrl.toUri())
            }
        }
    }

    override fun play() {
        player.start()
    }

    override fun pause() {
        player.pause()
    }

    override fun getPlayerView(): VideoView = player

    override fun isPlaying(): Boolean = player.isPlaying

}