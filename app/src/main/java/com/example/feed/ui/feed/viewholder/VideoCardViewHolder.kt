package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.VideoView
import androidx.core.net.toUri
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

class VideoCardViewHolder(itemView: View) : BaseViewHolder(itemView) {

    companion object {
        fun create(parent: ViewGroup): VideoCardViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_feed_video, parent, false)
            return VideoCardViewHolder(view)
        }
    }

    private val tvTitle = itemView.findViewById<TextView>(R.id.tv_video_title)
    private val tvDescription = itemView.findViewById<TextView>(R.id.tv_video_description)
    private val tvContent = itemView.findViewById<VideoView>(R.id.video_content)

    override fun bind(item: FeedItem) {
        tvTitle.text = item.title
        tvDescription.text = item.content
        tvContent.setVideoURI(item.videoUrl?.toUri())
        tvContent.setOnPreparedListener { player ->
            player.start()
        }
    }

}