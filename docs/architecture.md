# 架构设计

本项目采用 MVVM 架构模式,整体架构遵循单一职责原则,将应用划分为三个核心层次：  
1. UI层: 负责数据显示与用户交互。
2. 逻辑层: 负责状态管理与业务逻辑分发。
3. 数据层: 负责数据获取、持久化与缓存策略。

---

## UI层  
负责 UI 的渲染、用户交互事件的捕获以及性能优化的调度。该层不包含复杂的业务逻辑，只响应 ViewModel 的状态变化。
- **FeedActivity**：整个 Feed 流的入口。负责初始化 RecyclerView、配置 SwipeRefreshLayout，以及注册滑动监听与曝光检测。
- **CardRegistry**：实现卡片类型的解耦。Registry 负责分发 ViewType，Delegate 负责具体卡片的创建与绑定。此设计符合开闭原则，新增卡片类型无需修改 Adapter 核心代码。
## 逻辑层
作为 UI 层和数据层的桥梁。负责持有 UI 状态，处理业务逻辑，并将数据转换为 UI 可用的格式。
- **FeedViewModel**：Feed 流相关的 ViewModel
  - 管理 feedList (数据流)、isLoading (加载状态)、errorEvent (错误事件)。
  - 处理下拉刷新 (refresh) 和加载更多 (loadMore) 的逻辑。
  - 处理删卡 (deleteItem) 逻辑。

## 数据层
负责数据的获取、缓存策略的实施以及媒体资源的管理。对外暴露统一的数据接口，屏蔽数据来源的差异。
- **FeedRepository**：封装的数据源，随机下发卡片数据。请求数据时，优先尝试网络请求并写入本地数据库作为最新缓存，在网络请求失败时读取本地缓存。
- **FeedDatabase**：基于 Room 库实现的本地 SQLite 数据库封装，负责数据的持久化存储和查询。
- **MockService**：用本地数据模拟服务器下发的服务。
- **FakerApiService**：第三方免费 API FakerApi 封装的服务。

## 扩展性
- 新增卡片类型：  
  1. 创建卡片布局文件
  2. 继承 BaseViewHolder 实现 UI 逻辑
  3. 实现 CardDelegate 接口
  4. 在 FeedActivity 中注册新增的卡片类型
- 支持改变卡片的播放器，通过 VideoPlayable 进行解耦
- 服务端排版控制：支持根据下发数据的 spanSize 字段动态控制单列/双列布局。

## 目录结构说明
```
└─com.example.feed   
        ├─app
        │      FeedApplication.kt       // 全局入口，负责初始化 VideoCacheManager 全局单例
        │
        ├─core                          // 核心基础与通用功能模块
        │  ├─base
        │  │      BaseViewHolder.kt     // ViewHolder 基类，实现曝光调试蒙层逻辑
        │  │
        │  ├─exposure                   // 曝光模块
        │  │      ExposureManager.kt    // 曝光检测核心类，计算卡片可见比例并分发事件
        │  │      ext.kt                // RecyclerView 扩展函数，用于便捷绑定曝光监听器
        │  │      OnExposeListener.kt   // 曝光事件回调接口
        │  │
        │  ├─performance                // 性能优化模块
        │  │      ext.kt                // 性能相关扩展函数
        │  │      FeedPreloadManager.kt // 滑动预加载调度器
        │  │      LayoutPreloadManager.kt // XML 异步预加载
        │  │
        │  └─video                      // 视频播放与缓存模块
        │          ext.kt               // 视频相关扩展函数
        │          VideoAutoPlayManager.kt // 负责计算 RecyclerView 中心视频卡片并触发自动播放
        │          VideoCacheManager.kt // ExoPlayer 全局缓存单例
        │          VideoPlayable.kt     // 视频播放能力接口
        │          VideoPreloader.kt    // 实现视频预加载逻辑
        │
        ├─data                          // 数据层
        │  ├─model
        │  │      FeedEntity.kt         // Room 数据库实体类
        │  │      FeedItem.kt           // Feed 卡片数据类
        │  │
        │  ├─repository
        │  │      FeedRepository.kt     // 数据仓库，负责调度网络与本地数据库
        │  │
        │  └─source                     // 数据源
        │      ├─local
        │      │      FeedDao.kt        // Room 数据访问对象
        │      │      FeedDatabase.kt   // Room 数据库
        │      │      MockService.kt    // 本地模拟服务
        │      │
        │      └─remote
        │              FakerApiService.kt // 封装 faker api 服务
        │              FakerDTO.kt      // 网络传输对象
        │              RemoteProvider.kt // 网络客户端
        │
        └─ui                            // UI 层
            └─feed
                │  FeedActivity.kt      // 页面主入口
                │  FeedViewModel.kt     // 业务逻辑核心
                │
                ├─adapter
                │  │  FeedAdapter.kt    // 主列表适配器
                │  │  FeedDiffCallback.kt // 数据差异计算
                │  │
                │  ├─delegate           // 各类卡片的具体逻辑实现
                │  │      ImageCardDelegate.kt // 图片卡片代理
                │  │      TextCardDelegate.kt  // 文本卡片代理
                │  │      VideoCardDelegate.kt // 视频卡片代理
                │  │
                │  └─registry
                │          CardDelegate.kt     // 卡片代理接口
                │          CardRegistry.kt     // 卡片注册中心
                │
                └─viewholder            // 具体 ViewHolder
                        ImageCardViewHolder.kt // 图片卡片 UI 绑定
                        TextCardViewHolder.kt  // 文本卡片 UI 绑定
                        VideoCardViewHolder.kt // 视频卡片 UI 绑定
```
