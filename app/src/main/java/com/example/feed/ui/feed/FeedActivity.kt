package com.example.feed.ui.feed

import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.base.BaseActivity
import com.example.feed.ui.feed.adapter.FeedAdapter
import com.example.feed.ui.feed.adapter.delegate.ImageCardDelegate
import com.example.feed.ui.feed.adapter.delegate.TextCardDelegate
import com.example.feed.ui.feed.adapter.registry.CardRegistry

class FeedActivity : BaseActivity() {

    private val viewModel: FeedViewModel by lazy {
        FeedViewModel()
    }
    private val adapter: FeedAdapter = FeedAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        CardRegistry.register(TextCardDelegate())
        CardRegistry.register(ImageCardDelegate())

        val recyclerView = findViewById<RecyclerView>(R.id.feed_recycler_view)
        val layoutManager = GridLayoutManager(this, 2)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter

        viewModel.feedList.observe(this) { feedItems ->
            adapter.submitList(feedItems)
        }
    }
}