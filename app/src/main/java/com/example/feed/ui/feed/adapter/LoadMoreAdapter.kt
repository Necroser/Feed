package com.example.feed.ui.feed.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.google.android.material.loadingindicator.LoadingIndicator

class LoadMoreAdapter : RecyclerView.Adapter<LoadMoreAdapter.ViewHolder>() {

    companion object {
        const val LOAD_MORE_VIEW_TYPE = 999
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val loadingIndicator: LoadingIndicator = itemView.findViewById(R.id.loading_indicator)
    }

    private var _isLoadingMore = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.loading_layout, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.loadingIndicator.visibility = if (_isLoadingMore) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = 1

    override fun getItemViewType(position: Int) = LOAD_MORE_VIEW_TYPE

    fun setLoadingMore(loading: Boolean) {
        if (_isLoadingMore != loading) {
            _isLoadingMore = loading
            notifyDataSetChanged()
        }
    }

}