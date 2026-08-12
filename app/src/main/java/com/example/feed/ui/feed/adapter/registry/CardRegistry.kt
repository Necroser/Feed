package com.example.feed.ui.feed.adapter.registry

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.feed.core.base.BaseViewHolder
import com.example.feed.data.model.FeedItem

object CardRegistry {

    private const val INITIALIZER_FQN =
        "com.example.feed.ui.feed.adapter.registry.CardRegistryInitializer"

    private val delegates = mutableMapOf<Int, CardDelegate>()

    fun register(delegate: CardDelegate) {
        delegates[delegate.getItemViewType()] = delegate
    }

    /**
     * 自动注册全部被 @FeedCard 标注的卡片。
     *
     * 调用由 KSP 在编译期生成的 CardRegistryInitializer.registerAll()，
     * 从而免去手动逐个 register 的样板代码。使用反射调用是为了避免对
     * 生成类的编译期硬依赖（首次干净构建时该类尚未生成）。
     */
    fun autoRegister() {
        try {
            val clazz = Class.forName(INITIALIZER_FQN)
            val instance = clazz.getField("INSTANCE").get(null)
            clazz.getMethod("registerAll").invoke(instance)
        } catch (e: ClassNotFoundException) {
            throw IllegalStateException(
                "未找到生成的 $INITIALIZER_FQN，请确认已应用 KSP 处理器且存在被 @FeedCard 标注的卡片。",
                e
            )
        }
    }

    fun getDelegate(viewType: Int): CardDelegate? {
        return delegates[viewType]
    }

    fun createViewHolder(parent: ViewGroup, viewType: Int, recyclerView: RecyclerView?): BaseViewHolder {
        val delegate = delegates[viewType]
            ?: throw IllegalArgumentException("No delegate found for type: $viewType")
        return delegate.onCreateViewHolder(parent, recyclerView)
    }

    fun bindViewHolder(holder: BaseViewHolder, item: FeedItem, onLongClick: (FeedItem) -> Unit) {
        val delegate = delegates[item.type]
            ?: throw IllegalArgumentException("No delegate found for type: ${item.type}")
        delegate.onBindViewHolder(holder, item)
        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }
}