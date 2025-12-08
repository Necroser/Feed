# 性能优化
本文档阐述了 Feed 流客户端在性能优化方面的策略实现。

## 资源预加载
### 功能描述
通常情况下，资源的加载会在 Item 滑动进入屏幕后 bindViewHolder 时做。
通过监听滑动行为，预测即将进入屏幕的卡片，提前下载并解码图片或视频，提升用户体验的流畅度。

### 方案选型
基于 RecyclerView 的滑动位置，动态计算一个滑动窗口，只预加载窗口内的资源，
从而实现按需加载，通过调整滑动窗口大小的参数来平衡流量消耗与用户体验。

### 实现细节
- 核心类：FeedPreloadManager
监听 RecyclerView 的滚动，实时获取 LayoutManager.findLastVisibleItemPosition() 并计算目标区间做预加载逻辑。
- 图片预加载：利用 Coil 的 imageLoader.enqueue(request) 接口
- 视频预加载：视频体积较大，如果完整下载会导致大量资源的浪费，因此使用片段预加载的方式。  
  利用 ExoPlayer 及其缓存模块实现。构建全局单例 VideoCacheManager。预加载模块和播放器模块共享同一个 SimpleCache 实例和 CacheDataSourceFactory， 
确保预加载的数据能被播放器直接命中。


## 卡片 XML 异步加载
### 功能描述
Feed 流中包含图文、视频等多种复杂卡片。Android 原生的 XML 解析 (LayoutInflater.inflate) 包含大量的 IO 读取和反射操作，
耗时较长。如果在主线程中同步执行 onCreateViewHolder，会导致列表滑动时出现卡顿。通过开启子线程异步预渲染可以提升流畅度。

### 方案选型
利用 Jetpack 的 AsyncLayoutInflater 在子线程解析 XML，并将生成的 View 存入缓存池。在需要用到 view 时，直接在缓存池里拿。

### 实现细节
- 封装 LayoutPreloader，内部维护 SparseArray<LinkedList<View>>。Key 为 LayoutID，Value 为预加载好的 View 队列。
- 在从缓存池取出 View 时，通过代码动态重新设置 RecyclerView.LayoutParams，确保卡片布局正确。
- 监听 ScrollState，当列表处于 SCROLL_STATE_IDLE 状态时，补充 View 的缓存池。