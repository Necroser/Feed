package com.example.feed.card.annotation

/**
 * 标注一个卡片 Delegate，声明它所对应的卡片 viewType。
 *
 * 被该注解标注的类会在编译期被 KSP 处理器扫描，
 * 自动生成注册代码（CardRegistryInitializer），
 * 从而免去在 Activity 中手动调用 CardRegistry.register(...) 的样板代码。
 *
 * 使用约束：
 * - 被标注的类必须实现 CardDelegate 接口；
 * - 被标注的类必须提供无参构造函数（处理器生成 `ClassName()` 进行实例化）。
 *
 * @param viewType 该卡片对应的 viewType，需要与 FeedItem.type 保持一致，且全局唯一。
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class FeedCard(val viewType: Int)
