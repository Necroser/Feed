package com.example.feed.ui.feed

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.util.component1
import androidx.core.util.component2
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.base.BaseActivity
import com.example.feed.core.exposure.OnExposeListener
import com.example.feed.core.exposure.addOnExposeListener
import com.example.feed.core.exposure.excludeWhenDetectExposure
import com.example.feed.core.exposure.initExposureManager
import com.example.feed.core.exposure.resetExposureState
import com.example.feed.core.performance.clearCardPreload
import com.example.feed.core.performance.clearPreloadCache
import com.example.feed.core.performance.enablePreload
import com.example.feed.core.performance.preloadCard
import com.example.feed.core.video.enableAutoPlay
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.FeedAdapter
import com.example.feed.ui.feed.adapter.LoadMoreAdapter
import com.example.feed.ui.feed.adapter.delegate.ImageCardDelegate
import com.example.feed.ui.feed.adapter.delegate.TextCardDelegate
import com.example.feed.ui.feed.adapter.delegate.VideoCardDelegate
import com.example.feed.ui.feed.adapter.registry.CardRegistry
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.loadingindicator.LoadingIndicator
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout

/**
 * Activity to show feed items.
 */
class FeedActivity : BaseActivity() {

    companion object {
        private const val SPAN_COUNT = 2
        private const val SPAN_SIZE_FULL = 2
        private const val SPAN_SIZE_HALF = 1

        private const val PRELOAD_COUNT = 10
    }

    private val viewModel: FeedViewModel by viewModels()
    private val feedAdapter = FeedAdapter { showDeleteDialog(it) }
    private val loadMoreAdapter = LoadMoreAdapter()
    private val concatAdapter = ConcatAdapter(feedAdapter, loadMoreAdapter)
    private lateinit var recyclerView: RecyclerView
    private lateinit var refreshLayout: SmartRefreshLayout
    private lateinit var fab: FloatingActionButton
    private lateinit var loadingIndicator: LoadingIndicator
    private var scrollToTop = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        initViews()
        registerCards()
        initSwipeRefreshLayout()
        initRecyclerView()
        initFab()
        observeData()
    }

    override fun onDestroy() {
        super.onDestroy()
        recyclerView.clearCardPreload()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.feed_recycler_view)
        fab = findViewById(R.id.fab)
        refreshLayout = findViewById(R.id.refreshLayout)
        loadingIndicator = findViewById(R.id.loading_indicator)
    }

    private fun initFab() {
        fab.setOnClickListener {
            feedAdapter.isDebugMode = !feedAdapter.isDebugMode
            feedAdapter.notifyDataSetChanged()
        }
    }

    private fun registerCards() {
        CardRegistry.register(TextCardDelegate())
        CardRegistry.register(ImageCardDelegate())
        CardRegistry.register(VideoCardDelegate())
    }

    private fun initSwipeRefreshLayout() {
        refreshLayout.setOnRefreshListener {
            scrollToTop = true
            viewModel.isRefreshing.value = true
            viewModel.refresh()
        }
        val header = findViewById<ClassicsHeader>(R.id.header)
        header.setEnableLastTime(false)
    }

    private fun initRecyclerView() {
        val layoutManager = GridLayoutManager(this, SPAN_COUNT)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = concatAdapter
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                val (adapter, _) = concatAdapter.getWrappedAdapterAndPosition(position)
                return when (adapter) {
                    is FeedAdapter -> adapter.currentList[position].spanSize
                    is LoadMoreAdapter -> SPAN_SIZE_FULL
                    else -> SPAN_SIZE_HALF
                }

            }
        }
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (viewModel.isLoadingMore.value == true) return
                val layoutManager = recyclerView.layoutManager as GridLayoutManager
                val lastPos = layoutManager.findLastVisibleItemPosition()
                if (lastPos == concatAdapter.itemCount - 2) {
                    viewModel.loadMore()
                }
            }
        })
        recyclerView.initExposureManager { pos ->
            val (adapter, _) = concatAdapter.getWrappedAdapterAndPosition(pos)
            if (adapter is FeedAdapter) {
                adapter.currentList[pos]
            } else {
                FeedItem("", 0, 0, "")
            }
        }
        recyclerView.addOnExposeListener(object : OnExposeListener {
            val tag = "ExposureEventTest"
            override fun onExpose(item: FeedItem) {
                Log.d(tag, "item: ${item.id} exposed")
            }

            override fun onHalfExpose(item: FeedItem) {
                Log.d(tag, "item: ${item.id} half exposed")
            }

            override fun onFullExpose(item: FeedItem) {
                Log.d(tag, "item: ${item.id} fully exposed")
            }

            override fun onDisappear(item: FeedItem) {
                Log.d(tag, "item: ${item.id} disappear")
            }
        })
        recyclerView.excludeWhenDetectExposure(LoadMoreAdapter::class.java)
        recyclerView.enableAutoPlay()
        recyclerView.enablePreload(
            context = this,
            getImageUrl = { if (it in feedAdapter.currentList.indices) {
                feedAdapter.currentList[it].imageUrl
            } else {
                null
            }},
            getVideoUrl = { if (it in feedAdapter.currentList.indices) {
                feedAdapter.currentList[it].videoUrl
            } else {
                null
            }}
        )
        recyclerView.preloadCard(this) {
            preload(R.layout.item_feed_text, PRELOAD_COUNT, recyclerView)
            preload(R.layout.item_feed_image, PRELOAD_COUNT, recyclerView)
            preload(R.layout.item_feed_video, PRELOAD_COUNT, recyclerView)
        }
        concatAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                checkLoadMore()
            }

            override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
                checkLoadMore()
            }
        })

    }

    private fun observeData() {
        viewModel.isInitialLoading.observe(this) { isLoading ->
            if (isLoading) {
                recyclerView.visibility = View.INVISIBLE
                fab.visibility = View.INVISIBLE
                loadingIndicator.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                fab.visibility = View.VISIBLE
                loadingIndicator.visibility = View.GONE
            }

        }
        viewModel.feedList.observe(this) { feedItems ->
            feedAdapter.submitList(feedItems) {
                if (scrollToTop) {
                    recyclerView.scrollToPosition(0)
                    scrollToTop = false
                }
            }
        }
        viewModel.isLoadingMore.observe(this) { isLoadingMore ->
            loadMoreAdapter.setLoadingMore(isLoadingMore)
        }
        viewModel.isRefreshing.observe(this) { isRefreshing ->
            if (isRefreshing) {
                refreshLayout.autoRefresh()
            } else {
                refreshLayout.finishRefresh()
            }
            recyclerView.clearPreloadCache()
            recyclerView.resetExposureState()
        }
        viewModel.errorEvent.observe(this) {
            onLoadFail()
        }
    }

    private fun showDeleteDialog(item: FeedItem) {
        AlertDialog.Builder(this)
            .setTitle("NOTE")
            .setMessage("Are you sure you want to delete this item?")
            .setNegativeButton("No", { dialog, _ ->
                dialog.dismiss()
            })
            .setPositiveButton("Yes", { dialog, _ ->
                viewModel.deleteItem(item)
                dialog.dismiss()
            })
            .show()
    }

    private fun onLoadFail() {
        AlertDialog.Builder(this)
            .setTitle("ERROR")
            .setMessage("Failed to load.")
            .setPositiveButton("Confirm") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .show()
    }

    private fun checkLoadMore() {
        if (viewModel.isLoadingMore.value == true) {
            return
        }

        if (recyclerView.canScrollVertically(1)) {
            viewModel.loadMore()
        }
    }
}