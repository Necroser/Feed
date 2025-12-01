package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.core.performance.LayoutPreloadManager
import com.example.feed.core.performance.inflate
import com.example.feed.data.model.FeedItem

class ImageCardViewHolder(itemView: View) : BaseViewHolder(itemView) {

    companion object {
        fun create(parent: ViewGroup, recyclerView: RecyclerView?): ImageCardViewHolder {
            var view: View? = null
            if (recyclerView != null) {
                view = recyclerView.inflate(R.layout.item_feed_image, parent)
            }
            view = view ?: LayoutInflater.from(parent.context)
                .inflate(R.layout.item_feed_image, parent, false)
            return ImageCardViewHolder(view)
        }
    }

    private val ivCover = itemView.findViewById<ImageView>(R.id.iv_cover)
    private val tvImageTitle = itemView.findViewById<TextView>(R.id.tv_img_title)

    override fun bind(item: FeedItem) {
        tvImageTitle.text = item.title
        ivCover.load(item.imageUrl) {
            size(100,100)
        }
    }
}