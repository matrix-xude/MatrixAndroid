# PullRefresh 整体跟随下拉刷新组件使用指南

基于 Material3 官方 `PullToRefreshState` + `Modifier.pullToRefresh` 封装的**整体布局跟随下移式**下拉刷新组件（类似传统 View 体系下的 `SmartRefreshLayout` 经典体验），遵循 **State(官方) → Extensions → Layout** 三层分层设计，位移全在绘制层（`graphicsLayer`）执行，拉动期间零重组。

---

## 目录结构

```text
pullrefresh/
├── PullRefreshDefaults.kt                # 默认经典刷新头与 LocalPullRefreshUiConfig 全局覆写配置
├── PullRefreshExtensions.kt              # 中层：followPullContent / followPullHeader 绘制层跟随修饰符
├── FollowPullRefreshBox.kt               # 高层：开箱即用整体跟随下拉刷新容器
├── Route.kt                              # 路由注册
├── README.md                             # 本使用文档
└── demo/
    ├── PullRefreshBasicDemoScreen.kt        # 高层 FollowPullRefreshBox 默认经典刷新头示例
    ├── PullRefreshCustomHeaderDemoScreen.kt # 单页自定义刷新头示例
    ├── PullRefreshModifierDemoScreen.kt     # 官方 State + 中层 Modifier 自由组合示例
    └── PullRefreshFullLinkDemoScreen.kt     # FollowPullRefreshBox + CollapsingHeaderLayout + PagingLazyColumn 三合一联动
```

---

## 一、快速上手：使用 `FollowPullRefreshBox`（推荐）

```kotlin
var isRefreshing by remember { mutableStateOf(false) }

FollowPullRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = {
        isRefreshing = true
        // 执行刷新请求，结束后置回 false
    },
    modifier = Modifier.fillMaxSize()
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(dataList, key = { it.id }) { ItemRow(it) }
    }
}
```

### 自定义刷新头（单页覆写 & 全局覆写）

覆写优先级：**单页 `header` 参数 > `LocalPullRefreshUiConfig` 全局配置 > `PullRefreshDefaults.ClassicHeader`**。

```kotlin
// 单页覆写
FollowPullRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = { refresh() },
    threshold = 84.dp,
    header = { state, refreshing ->
        val isReady by remember(state) { derivedStateOf { state.distanceFraction >= 1f } }
        MyBrandHeader(
            progress = state.distanceFraction,
            isReady = isReady,
            isRefreshing = refreshing
        )
    }
) {
    // content...
}

// 全局覆写（在 App 顶层包裹一次即可）
val appRefreshConfig = remember {
    PullRefreshUiConfig(
        header = { state, refreshing ->
            PullRefreshDefaults.ClassicHeader(
                state = state,
                isRefreshing = refreshing,
                pullText = "下拉加载最新",
                releaseText = "松手立即刷新",
                refreshingText = "正在加载..."
            )
        }
    )
}
CompositionLocalProvider(LocalPullRefreshUiConfig provides appRefreshConfig) {
    AppContent()
}
```

---

## 二、进阶用法：使用官方 `State` + 中层 `Modifier` 自由组合

```kotlin
val pullState = rememberPullToRefreshState()
val threshold = PullRefreshDefaults.Threshold

Box(
    modifier = Modifier
        .fillMaxSize()
        .clipToBounds()
        .pullToRefresh(
            isRefreshing = isRefreshing,
            state = pullState,
            threshold = threshold,
            onRefresh = { refresh() }
        )
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .followPullContent(state = pullState, threshold = threshold)
    ) {
        // items...
    }

    PullRefreshDefaults.ClassicHeader(
        state = pullState,
        isRefreshing = isRefreshing,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .followPullHeader(state = pullState, threshold = threshold)
    )
}
```

---

## 三、公开 API 说明

### 1. 高层容器：`FollowPullRefreshBox`

| 参数 | 默认值 | 说明 |
| --- | --- | --- |
| `isRefreshing` | 必填 | 当前是否处于刷新中状态 |
| `onRefresh` | 必填 | 达到阈值松手后的刷新回调 |
| `state` | `rememberPullToRefreshState()` | Material3 官方下拉刷新状态 |
| `enabled` | `true` | 是否启用下拉刷新 |
| `threshold` | `PullRefreshDefaults.Threshold` (`72.dp`) | 触发刷新的下拉阈值高度 |
| `maxPullFraction` | `PullRefreshDefaults.MaxPullFraction` (`1.6f`) | 最大视觉阻尼下拉倍率 |
| `header` | `null` | 单页自定义刷新头插槽 |
| `content` | 必填 | 可滚动内容（支持 `LazyColumn`、`PagingLazyColumn`、`CollapsingHeaderLayout`） |

### 2. 中层修饰符：`PullRefreshExtensions`

| API | 说明 |
| --- | --- |
| `Modifier.followPullContent(state, threshold, maxPullFraction)` | 驱动内容区域随下拉同步下移（绘制阶段执行，零重组） |
| `Modifier.followPullHeader(state, threshold, maxPullFraction)` | 驱动刷新头紧贴内容顶部，从容器外侧平滑下移露出（绘制阶段执行，零重组） |

### 3. 默认配置：`PullRefreshDefaults` & `LocalPullRefreshUiConfig`

- `PullRefreshDefaults.ClassicHeader(...)`：内置三态经典刷新头（箭头平滑 180° 旋转 + Material3 `CircularProgressIndicator`）。
- `LocalPullRefreshUiConfig` + `PullRefreshUiConfig`：全局刷新头覆写入口。

---

## 四、注意事项

1. **自定义刷新头避免高频重组**：在自定义 `header` 中，位移/缩放动效请放进 `graphicsLayer { ... }` 读取 `state.distanceFraction`；若需根据是否越过阈值切换文案，请用 `derivedStateOf { state.distanceFraction >= 1f }` 包裹。
2. **与 `CollapsingHeaderLayout`、`PagingLazyColumn` 嵌套**：直接将 `FollowPullRefreshBox` 放在最外层包裹即可，嵌套滚动链会自动按“列表回顶 → 展开折叠栏 → 触发下拉刷新”顺序协作。
3. **完整参考示例**：见 `demo/` 子包下 4 个演示页面。
