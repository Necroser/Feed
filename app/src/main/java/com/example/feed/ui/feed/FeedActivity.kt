package com.example.feed.ui.feed

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.exposure.OnExposeListener
import com.example.feed.core.exposure.addOnExposeListener
import com.example.feed.core.exposure.initExposureManager
import com.example.feed.core.exposure.pauseExposure
import com.example.feed.core.exposure.resetExposureState
import com.example.feed.core.exposure.resumeExposure
import com.example.feed.core.metrics.FrameMetricsMonitor
import com.example.feed.core.performance.clearCardPreload
import com.example.feed.core.performance.clearPreloadCache
import com.example.feed.core.performance.enablePreload
import com.example.feed.core.performance.preloadCard
import com.example.feed.core.video.enableAutoPlay
import com.example.feed.data.model.FeedItem
import com.example.feed.ui.feed.adapter.FeedAdapter
import com.example.feed.ui.feed.adapter.registry.CardRegistry
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.loadingindicator.LoadingIndicator
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout

/**
 * Hosts the entire feed experience: list display, refresh/load-more, autoplay, exposure, and preload.
 */
class FeedActivity : AppCompatActivity() {

    companion object {
        private const val SPAN_COUNT = 2
        private const val PRELOAD_COUNT = 10
    }

    private val viewModel: FeedViewModel by viewModels()
    private val feedAdapter = FeedAdapter { showDeleteDialog(it) }
    private val frameMetricsMonitor by lazy { FrameMetricsMonitor(this) }
    private lateinit var recyclerView: RecyclerView
    private lateinit var refreshLayout: SmartRefreshLayout
    private lateinit var fab: FloatingActionButton
    private lateinit var loadingIndicator: LoadingIndicator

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

    override fun onStart() {
        super.onStart()
        recyclerView.resumeExposure()
    }

    override fun onStop() {
        super.onStop()
        recyclerView.pauseExposure()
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
        // 长按 FAB 开始/停止帧率采样，用于量化滚动性能（结果输出到 Logcat: FrameMetricsMonitor）
        fab.setOnLongClickListener {
            if (frameMetricsMonitor.isMonitoring()) {
                val stats = frameMetricsMonitor.stop()
                Toast.makeText(
                    this,
                    stats?.let { "采样结束: 卡顿率 ${"%.1f".format(it.jankRate)}%, P90 ${"%.1f".format(it.p90Ms)}ms" }
                        ?: "采样结束",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                frameMetricsMonitor.start("scroll")
                Toast.makeText(this, "开始帧率采样，滚动列表后再次长按结束", Toast.LENGTH_SHORT).show()
            }
            true
        }
    }

    /**
     * 注册全部卡片 Delegate。
     *
     * 卡片通过 @FeedCard 注解声明，由 KSP 在编译期生成注册代码，
     * 这里一行 autoRegister() 即完成全部注册，新增卡片类型无需改动此处。
     */
    private fun registerCards() {
        CardRegistry.autoRegister()
    }

    /**
     * Configures SmartRefreshLayout
     */
    private fun initSwipeRefreshLayout() {
        refreshLayout.setOnRefreshListener {
            viewModel.refresh()
        }
        refreshLayout.setEnableLoadMore(true)
        refreshLayout.setEnableLoadMoreWhenContentNotFull(true)
        refreshLayout.setOnLoadMoreListener {
            viewModel.loadMore { refreshLayout.finishLoadMore(true) }
        }
        val header = findViewById<ClassicsHeader>(R.id.header)
        header.setEnableLastTime(false)
    }

    /**
     * Sets up RecyclerView: exposure, autoplay, card preloading.
     */
    private fun initRecyclerView() {
        val layoutManager = GridLayoutManager(this, SPAN_COUNT)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = feedAdapter
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int) = feedAdapter.currentList[position].spanSize
        }
        recyclerView.initExposureManager { pos ->
            feedAdapter.currentList[pos]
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

            override fun onValidExpose(item: FeedItem, durationMs: Long) {
                // 有效曝光：面积达标且停留时长达标，通常在此处上报埋点
                Log.d(tag, "item: ${item.id} VALID exposed, stayed ${durationMs}ms")
            }
        })
        recyclerView.enableAutoPlay()
        recyclerView.enablePreload(
            context = this,
            scope = lifecycleScope,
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
    }

    /**
     * Hooks liveData to UI
     */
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
            feedAdapter.submitList(feedItems)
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
}