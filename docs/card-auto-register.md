# 卡片注解自动注册（KSP 编译期代码生成）

本文档描述 Feed 流卡片的「注解 + 编译期自动注册」机制，用于替代原先在 `FeedActivity` 中手动逐个调用 `CardRegistry.register(...)` 的样板代码。

## 一、背景与问题

原方案中，每新增一种卡片类型，需要三步且其中一步侵入页面代码：

1. 实现 `CardDelegate`；
2. 编写 `ViewHolder`；
3. **在 `FeedActivity.registerCards()` 中手动 `CardRegistry.register(XxxDelegate())`**。

第 3 步的问题：
- 卡片的「定义」与「注册」分散在两处，容易漏注册；
- 页面代码与具体卡片类型耦合，违反开闭原则；
- 卡片数量增多后注册列表膨胀，维护成本上升。

## 二、方案选型

| 方案 | 原理 | 运行时开销 | 类型安全 | 结论 |
|---|---|---|---|---|
| 运行时反射扫描 | 启动时扫描 dex/classpath 找注解类 | 高（扫描慢、影响启动） | 弱 | 否 |
| 手动注册表 | 维护一个中心 List | 低 | 强 | 有样板代码 |
| **注解 + KSP 编译期生成** | 编译期扫描注解生成注册代码 | **零**（等价手写代码） | 强 | **采用** |

选择 **KSP（Kotlin Symbol Processing）**：在编译期扫描注解并用 KotlinPoet 生成注册代码，运行时零反射扫描开销，等价于手写但无需人工维护。相比 KAPT，KSP 直接操作 Kotlin 符号、编译更快，是官方推荐的注解处理方案。

## 三、模块结构

为满足「处理器需运行在编译期 JVM、且不能与被处理代码同模块」的约束，拆分为两个纯 Kotlin 模块：

```
:card-annotation   // 注解定义（app 与 processor 共同依赖）
    └─ FeedCard.kt
:card-processor    // KSP 处理器（app 通过 ksp(...) 依赖）
    └─ CardProcessor.kt
    └─ resources/META-INF/services/...SymbolProcessorProvider  // SPI 注册
:app
    ├─ ksp(project(":card-processor"))
    └─ implementation(project(":card-annotation"))
```

## 四、核心实现

### 1. 注解定义

```kotlin
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class FeedCard(val viewType: Int)
```

- `SOURCE` 保留级别：仅编译期可见，不进入字节码，运行时零占用。

### 2. 卡片声明（使用方）

```kotlin
@FeedCard(viewType = FeedItem.TYPE_TEXT)
class TextCardDelegate : CardDelegate { ... }
```

### 3. KSP 处理器（`CardProcessor`）

处理流程：
1. `resolver.getSymbolsWithAnnotation("...FeedCard")` 取出所有被标注的类；
2. 校验：必须是 `class`、必须实现 `CardDelegate`、`viewType` 全局唯一（否则 `logger.error` 编译期报错）；
3. 用 KotlinPoet 生成 `object CardRegistryInitializer.registerAll()`，内部对每个卡片生成一行 `CardRegistry.register(XxxDelegate())`，并按 viewType 排序保证输出稳定；
4. `writeTo(codeGenerator, aggregating = false)` 输出，增量编译友好。

生成结果示意（`build/generated/ksp/.../CardRegistryInitializer.kt`）：

```kotlin
public object CardRegistryInitializer {
    public fun registerAll() {
        CardRegistry.register(TextCardDelegate())
        CardRegistry.register(ImageCardDelegate())
        CardRegistry.register(VideoCardDelegate())
    }
}
```

### 4. 运行时调用

`CardRegistry.autoRegister()` 通过反射调用生成类：

```kotlin
fun autoRegister() {
    val clazz = Class.forName("...CardRegistryInitializer")
    val instance = clazz.getField("INSTANCE").get(null) // Kotlin object 的静态实例
    clazz.getMethod("registerAll").invoke(instance)
}
```

> 此处用反射调用生成类，是为了避免对「尚未生成的类」产生编译期硬依赖（首次干净构建时该类还不存在）。反射仅在页面初始化时执行一次，无性能影响。

页面侧从三行手动注册简化为一行：

```kotlin
private fun registerCards() {
    CardRegistry.autoRegister()
}
```

## 五、新增卡片类型的成本对比

| 步骤 | 改造前 | 改造后 |
|---|---|---|
| 实现 Delegate | 需要 | 需要（加一行 `@FeedCard`） |
| 编写 ViewHolder | 需要 | 需要 |
| **修改页面注册代码** | **需要** | **不需要** |

新增卡片对页面代码「零侵入」，真正实现开闭原则。

## 六、可复用/可扩展点

- 编译期校验（viewType 唯一、必须实现接口）把错误从「运行时崩溃」提前到「编译期报错」；
- `@FeedCard` 可扩展更多元信息（如 spanSize 默认值、卡片名等），生成更丰富的注册元数据；
- 该「注解 + KSP 生成注册表」模式可推广到路由表、埋点表、序列化器注册等场景。
