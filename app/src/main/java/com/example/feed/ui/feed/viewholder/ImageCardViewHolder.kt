package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.core.performance.inflate
import com.example.feed.data.model.FeedItem

class ImageCardViewHolder(itemView: View) : BaseViewHolder(itemView) {

    companion object {
        fun create(parent: ViewGroup, recyclerView: RecyclerView?): ImageCardViewHolder {
            var view: View? = null
            if (recyclerView != null) {
                view = recyclerView.inflate(R.layout.item_feed_image, parent) {
                    val layoutParams = if (this.layoutParams != null) {
                        (((this as CardView).layoutParams) as ViewGroup.MarginLayoutParams).apply {
                            width = ViewGroup.LayoutParams.MATCH_PARENT
                            height = resources.getDimensionPixelSize(R.dimen.card_height)
                        }
                    } else {
                        ViewGroup.MarginLayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            resources.getDimensionPixelSize(R.dimen.card_height)
                        )
                    }
                    layoutParams.setMargins(4, 4, 4, 4)
                    this.layoutParams = layoutParams
                    (this as CardView).radius = resources.getDimension(R.dimen.card_corner_radius)
                    elevation = resources.getDimension(R.dimen.card_elevation)
                }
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