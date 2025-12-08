package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.core.performance.inflate
import com.example.feed.core.video.VideoCacheManager
import com.example.feed.core.video.VideoPlayable
import com.example.feed.data.model.FeedItem

class VideoCardViewHolder(itemView: View) : BaseViewHolder(itemView), VideoPlayable {

    companion object {
        fun create(parent: ViewGroup, recyclerView: RecyclerView?): VideoCardViewHolder {
            var view: View? = null
            if (recyclerView != null) {
                view = recyclerView.inflate(R.layout.item_feed_video, parent) {
                    val layoutParams = if (this.layoutParams != null) {
                        (((this as CardView).layoutParams) as ViewGroup.MarginLayoutParams).apply {
                            width = ViewGroup.LayoutParams.MATCH_PARENT
                            height = resources.getDimensionPixelSize(R.dimen.video_card_height)
                        }
                    } else {
                        ViewGroup.MarginLayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            resources.getDimensionPixelSize(R.dimen.video_card_height)
                        )
                    }
                    layoutParams.setMargins(4, 4, 4, 4)
                    this.layoutParams = layoutParams
                    (this as CardView).radius = resources.getDimension(R.dimen.card_corner_radius)
                    elevation = resources.getDimension(R.dimen.card_elevation)
                }
            }
            view = view ?: LayoutInflater.from(parent.context)
                .inflate(R.layout.item_feed_video, parent, false)
            return VideoCardViewHolder(view)
        }
    }

    private val tvTitle = itemView.findViewById<TextView>(R.id.tv_video_title)
    private val tvDescription = itemView.findViewById<TextView>(R.id.tv_video_description)
    private val playerView = itemView.findViewById<PlayerView>(R.id.video_player)
    private var exoPlayer: ExoPlayer? = null

    override fun bind(item: FeedItem) {
        tvTitle.text = item.title
        tvDescription.text = item.content
        item.videoUrl?.let {
            initPlayer(it)
        }
    }

    override fun play() {
        exoPlayer?.play()
    }

    override fun pause() {
        exoPlayer?.pause()
    }

    override fun getPlayerView(): PlayerView = playerView

    override fun isPlaying(): Boolean = exoPlayer?.isPlaying ?: false

    private fun initPlayer(url: String) {
        if (exoPlayer == null) {
            val mediaSourceFactory = DefaultMediaSourceFactory(VideoCacheManager.getCacheDataSourceFactory())
            exoPlayer = ExoPlayer.Builder(itemView.context)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()
            playerView.player = exoPlayer
        }

        exoPlayer!!.setMediaItem(MediaItem.fromUri(url))
        exoPlayer!!.prepare()
    }

    fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
        playerView.player = null
    }

}