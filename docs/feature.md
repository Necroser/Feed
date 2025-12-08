# 核心功能点
本文档详细阐述了 Feed 流客户端的核心业务功能实现，包括功能描述及方案选型。

---

## 多种卡片样式混排
### 功能描述
支持文本、图片、视频等多种卡片类型的混合排版，并支持在无需修改原有代码的情况下扩展卡片类型。
### 方案选型
原生 Adapter 的 getItemViewType 会导致代码中使用大量的 if-else，新增卡片类型时需要修改代码。

为支持扩展新的卡片类型，使用代理模式，引入注册中心和代理类，将卡片类型和列表适配器解耦。
新增卡片类型仅需编写一个新的 Delegate 并注册，实现插件式扩展。
### 实现细节
- CardDelegate: 定义统一接口，负责具体卡片的 onCreate 和 onBind
- CardRegistry: 注册中心。Adapter 不直接依赖具体的卡片实现，而是通过 Registry 根据 ViewType 查找对应的 Delegate
- FeedAdapter：不再包含具体业务逻辑，而是调用 CardRegistry.onCreateViewHolder 和 CardRegistry.bindViewHolder 实现具体逻辑

## 数据本地缓存
### 功能描述
在网络请求失败的情况下，使用本地缓存进行展示。

### 方案选型
持久化存储可以用文件或 Shared Preference 实现。但文件读写效率低，Shared Preference 只支持简单的键值对存储。

使用 Room 数据库组件可以存储复杂对象，是处理结构化数据的业界标准

### 实现细节
- FeedDao：提供访问数据的接口对象
- FeedDatabase：提供数据库实例对象
- FeedRepository：实现调度逻辑，在网络加载失败时调用本地缓存。

## 曝光事件
### 功能描述
准确统计 Feed 卡片在屏幕上的曝光程度并执行相应的回调。曝光事件包括：
- 卡片露出
- 卡片露出超过 50%
- 卡片完整露出
- 卡片消失
### 方案选型
卡片曝光核心逻辑为计算可见区域与卡片的面积比，因此通过监听滚动和布局变化，实时计算像素坐标实现。
### 实现细节
核心类为 ExposureManager，负责计算可见区域的比值，并与 RecyclerView 绑定。
- 核心算法：遍历屏幕上的 ViewHolder，调用 view.getGlobalVisibleRect() 获取可见区域高度，计算 ratio = visibleHeight / viewHeight
- 去重：内部维护 Map，只有当状态发生跃迁时才触发回调，防止滑动过程中的重复上报。
- 触发时机：OnScrollListener（用户主动滚动屏幕）、AdapterDataObserver（下拉刷新、加载更多）

## 曝光事件测试工具
### 功能描述
为了验证曝光事件的准确性，在 APP 内开发调试工具测试曝光是否准确。
### 方案选型
可以通过在曝光事件的回调中打印日志验证，但看日志非常不直观，难以调试临界状态。

因此考虑通过在原位置添加可视化蒙层实现，在卡片上覆盖半透明色块和文字，能直观看到卡片滑入滑出时的状态变化。
### 实现细节
修改 BaseViewHolder，通过代码动态 addView 一个调试蒙层，并对外提供 setDebugInfo 和 setTextGravity 设置调试信息。

## 下拉刷新
### 功能描述
类似”今日头条“的下拉刷新体验，下拉时内容跟随手指整体下移，顶部露出刷新头部。
![今日头条刷新样式](images/今日头条下拉刷新.jpg)

### 方案选型
原生 SwipeRefreshLayout 样式固定，无法实现内容跟随手指整体下移。

使用成熟库 SmartRefreshLayout，支持多种下拉刷新样式。

### 实现细节
将 SmartRefreshLayout 作为 RecyclerView 的父布局，并自定义 header 和 footer，分别在下拉刷新和加载更多时展示。

