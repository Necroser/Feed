package com.example.feed.ui.feed.viewholder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.core.performance.inflate
import com.example.feed.data.model.FeedItem

class TextCardViewHolder(itemView: View) : BaseViewHolder(itemView) {

    companion object {
        fun create(parent: ViewGroup, recyclerView: RecyclerView?): TextCardViewHolder {
            var view: View? = null
            if (recyclerView != null) {
                view = recyclerView.inflate(R.layout.item_feed_text, parent) {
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
                .inflate(R.layout.item_feed_text, parent, false)
            return TextCardViewHolder(view)
        }
    }

    private val tvTitle = itemView.findViewById<TextView>(R.id.tv_title)
    private val tvContent = itemView.findViewById<TextView>(R.id.tv_content)

    override fun bind(item: FeedItem) {
        tvTitle.text = item.title
        tvContent.text = item.content
    }
}