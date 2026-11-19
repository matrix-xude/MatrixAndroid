# Paging 列表状态与分页组件使用指南

面向 Compose 的列表多态切换与上拉分页组件（BRVAH 思路的 Compose 化封装），遵循 **State → Extensions → Layout** 三层分层设计，支持 `LazyColumn` 与 `LazyVerticalGrid`。

核心特性：
- **距底 N 条自动预加载 + 防抖去重**（内置不满一屏不自动触发开关）
- **整页四态切换**（`Loading` / `Empty` / `Error` / `Content`），占位页天然响应 `NestedScroll`（可直接联动 `PullToRefresh` 与 `CollapsingHeaderLayout`）
- **两级样式覆写**：默认提供 Material3 风格占位页与 Footer，支持单页覆写与 `LocalPagingUiConfig` 全局覆写

---

## 目录结构

```text
paging/
├── PagingState.kt                    # 底层：PageState & LoadMoreState 状态模型
├── PagingDefaults.kt                 # 默认 Material3 样式与全局覆写配置
├── PagingExtensions.kt               # 中层：LoadMoreEffect / loadMoreFooter / PagingPlaceholderContainer
├── PagingLazyColumn.kt               # 高层：开箱即用分页列表容器
├── PagingLazyVerticalGrid.kt         # 高层：开箱即用分页网格容器
├── Route.kt                          # 路由注册
├── README.md                         # 本使用文档
└── demo/
    ├── PagingColumnDemoScreen.kt           # 高层 PagingLazyColumn 示例
    ├── PagingGridCustomFooterDemoScreen.kt # 高层 Grid + 自定义 Footer/空态示例
    ├── PagingModifierDemoScreen.kt         # 中层积木自由组合 + 全局覆写示例
    └── PagingCollapsingDemoScreen.kt       # 与 CollapsingHeaderLayout 联动示例
```

---

## 一、快速上手：使用高层容器（推荐）

### 1. 分页列表 `PagingLazyColumn`

```kotlin
var pageState by remember { mutableStateOf<PageState>(PageState.Content) }
var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }

PagingLazyColumn(
    modifier = Modifier.fillMaxSize(),
    pageState = pageState,
    loadMoreState = loadMoreState,
    prefetchDistance = 3,              // 距底部还剩 3 条时自动触发 onLoadMore
    onRetryPage = { reloadFirstPage() },
    onLoadMore = { loadNextPage() }
) {
    items(items = dataList, key = { it.id }) { item ->
        ItemRow(item)
    }
}
```

### 2. 分页网格 `PagingLazyVerticalGrid`（Footer 自动跨整行）

```kotlin
PagingLazyVerticalGrid(
    columns = GridCells.Fixed(2),
    modifier = Modifier.fillMaxSize(),
    pageState = pageState,
    loadMoreState = loadMoreState,
    prefetchDistance = 4,
    contentPadding = PaddingValues(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    onRetryPage = { reloadFirstPage() },
    onLoadMore = { loadNextPage() },
    // 可选：单页覆写任意占位页或 Footer（未传则使用全局配置 / 默认 Material3 样式）
    emptyContent = { MyCustomEmptyView() },
    footerNoMoreContent = { Text("已展示全部商品") }
) {
    items(items = cards, key = { it.id }) { card ->
        ProductCard(card)
    }
}
```

---

## 二、进阶用法：中层积木自由组合

若已有原生 `LazyColumn` / `LazyVerticalGrid` 不想替换容器，可直接挂载中层积木：

```kotlin
val listState = rememberLazyListState()

// 1. 挂载距底 N 条自动预加载与去重监听
LoadMoreEffect(
    listState = listState,
    loadMoreState = loadMoreState,
    prefetchDistance = 3,
    onLoadMore = { loadNextPage() }
)

// 2. 原生 LazyColumn 自由编排 Header / StickyHeader / 多布局
LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
    item { MyHeader() }
    items(items = dataList, key = { it.id }) { ItemRow(it) }

    // 3. 一行追加分页 Footer（LazyGridScope 同样提供 loadMoreFooter，自动跨满整行）
    loadMoreFooter(
        state = loadMoreState,
        onRetry = { loadNextPage() }
    )
}
```

空态/错误态占位需要响应外层 `PullToRefresh` 或 `CollapsingHeaderLayout` 嵌套滑动时，直接用 `PagingPlaceholderContainer` 包裹即可：

```kotlin
PagingPlaceholderContainer(modifier = Modifier.fillMaxSize()) {
    PagingDefaults.PageEmpty(text = "暂无数据")
}
```

---

## 三、全局与单页样式覆写

覆写优先级：**单页参数覆写 > `LocalPagingUiConfig` 全局覆写 > `PagingDefaults` 默认 Material3 样式**。

在 App 顶层统一替换全应用的空态/错误态/Footer 样式：

```kotlin
val appPagingConfig = remember {
    PagingUiConfig(
        pageEmpty = { AppEmptyView() },
        footerNoMore = { PagingDefaults.FooterNoMore(text = "没有更多内容了") }
    )
}

CompositionLocalProvider(LocalPagingUiConfig provides appPagingConfig) {
    AppContent()
}
```

---

## 四、公开 API 说明

### 1. 状态模型：`PageState` & `LoadMoreState`

| 类型 | 状态值 | 说明 |
| --- | --- | --- |
| `PageState` | `Loading` / `Empty` / `Error(message, throwable)` / `Content` | 控制整页四态切换 |
| `LoadMoreState` | `Idle` / `Loading` / `Error(message, throwable)` / `NoMore` | 控制底部预加载与 Footer 展示；仅 `Idle` 时允许触发自动预加载 |

### 2. 中层积木：`PagingExtensions`

| API | 说明 |
| --- | --- |
| `LoadMoreEffect(listState / gridState, loadMoreState, enabled = true, prefetchDistance = 3, enableLoadMoreIfNotFullPage = false, onLoadMore)` | 绑定至原生 `LazyListState` / `LazyGridState`，实现距底 N 条自动预加载与防抖去重；`enabled = false` 时禁止触发，恢复为 `true` 后自动按当前状态重新评估 |
| `LazyListScope.loadMoreFooter(state, onRetry, showNoMore = true, loadingContent, errorContent, noMoreContent)` | 在原生 `LazyColumn` 末尾追加分页 Footer（`Idle` 时不占位） |
| `LazyGridScope.loadMoreFooter(...)` | 在原生 `LazyVerticalGrid` 末尾追加分页 Footer，自动占满整行 |
| `PagingPlaceholderContainer(modifier, contentAlignment, content)` | 支持响应 `NestedScroll` 的整页占位容器 |

### 3. 高层容器：`PagingLazyColumn` & `PagingLazyVerticalGrid`

| 常用参数 | 默认值 | 说明 |
| --- | --- | --- |
| `pageState` | `PageState.Content` | 整页状态 |
| `loadMoreState` | `LoadMoreState.Idle` | 分页加载状态 |
| `loadMoreEnabled` | `true` | 是否允许触发加载更多（含滑动预加载与错误 Footer 重试）；下拉刷新时可传 `!isRefreshing`，恢复后自动重新评估 |
| `prefetchDistance` | Column `3` / Grid `4` | 距离底部剩余 N 条时触发 `onLoadMore` |
| `enableLoadMoreIfNotFullPage` | `false` | 数据不满一屏时是否允许自动触发加载更多 |
| `showNoMoreWhenNotFullPage` | `false` | 数据不满一屏时是否显示“没有更多”Footer |
| `onRetryPage` | `null` | 首屏错误页点击重试回调 |
| `onLoadMore` | `null` | 滑动预加载及错误 Footer 点击重试回调 |
| `loadingContent` / `emptyContent` / `errorContent` | `null` | 单页覆写整页占位 UI |
| `footerLoadingContent` / `footerErrorContent` / `footerNoMoreContent` | `null` | 单页覆写底部 Footer UI |

### 4. 默认配置：`PagingDefaults` & `LocalPagingUiConfig`

- `PagingDefaults`：提供 `PageLoading`、`PageEmpty`、`PageError`、`FooterLoading`、`FooterError`、`FooterNoMore` 六个可直接复用的默认 Material3 组件。
- `LocalPagingUiConfig`：全局覆写入口，搭配 `PagingUiConfig` 使用。

---

## 五、注意事项

1. **`onLoadMore` 防连点建议**：`LoadMoreEffect` 已对滑动预加载做好去重，但 `onLoadMore` 同时也绑定在错误 Footer 的点击重试上，建议业务加载方法入口加上 `if (loadMoreState == LoadMoreState.Loading) return` 防止用户快速连点重试。
2. **与 `CollapsingHeaderLayout` / `PullToRefresh` 联动**：`PagingLazyColumn` 的空态/错误态/加载态均已内置 `PagingPlaceholderContainer`，在空页面上下滑动依然能正常驱动外层折叠吸顶或下拉刷新。
3. **完整参考示例**：见 `demo/` 子包下 4 个演示页面。
