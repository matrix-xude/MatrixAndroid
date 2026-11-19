# CollapsingHeader 折叠吸顶组件使用指南

仿 `CoordinatorLayout` 的 Compose 折叠吸顶组件，遵循 **State → Modifier → Layout** 三层分层设计，所有位移动画均在绘制阶段（`graphicsLayer`）执行，滑动期间零重组。

提供两种使用方式：
- **标准场景（推荐）**：直接使用 `CollapsingHeaderLayout`，自动测量高度并支持顶部常驻（`.pin()`）与底部吸顶（`.sticky()`）。
- **定制场景**：脱离容器，直接组合 `rememberCollapsingHeaderState(maxOffset = ...)` 与 `collapsing...` 系列 `Modifier` 自由拼装。

---

## 目录结构

```text
collapsing/
├── CollapsingHeaderState.kt          # 底层：State & NestedScrollConnection
├── CollapsingHeaderExtensions.kt     # 中层：collapsing... 语义化 Modifier 扩展
├── CollapsingHeaderLayout.kt         # 高层：开箱即用折叠容器与 CollapsingHeaderScope
├── Route.kt                          # 路由注册
├── README.md                         # 本使用文档
└── demo/
    ├── CollapsingLayoutDemoScreen.kt   # 高层 CollapsingHeaderLayout 示例
    └── CollapsingModifierDemoScreen.kt # 底层 State + 中层 Modifier 自由组合示例
```

---

## 一、快速上手：使用 `CollapsingHeaderLayout`（推荐）

绝大多数页面（沉浸式大图 + 顶部导航栏 + 底部吸顶 TabBar + 列表）直接用 `CollapsingHeaderLayout` 即可，**无需手算任何高度与坐标**：

```kotlin
val state = rememberCollapsingHeaderState()

CollapsingHeaderLayout(
    modifier = Modifier.fillMaxSize(),
    state = state,
    header = {
        // 1. 默认可折叠区（不加 pin/sticky）：随滑动 1:1 上移
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clipToBounds()
                .collapsingDraggable() // 让 Header 区域支持直接拖拽与惯性 Fling
        ) {
            Image(
                painter = painterResource(R.drawable.compose_bg_xiaozi),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .collapsingParallax(state, ratio = 0.45f, scaleDelta = 0.05f)
            )
            Text(
                text = "大标题",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .collapsingFadeOut(state, startProgress = 0f, endProgress = 0.65f)
            )
        }

        // 2. 顶部常驻区 (.pin)：固定在顶部 y = 0 不动
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .pin(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "小标题",
                modifier = Modifier.collapsingFadeIn(state, startProgress = 0.8f, endProgress = 1f)
            )
        }

        // 3. 底部吸顶区 (.sticky)：自动排在大图下方，滑到 .pin() 下方后吸顶
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .sticky()
                .collapsingDraggable()
        ) {
            // Tabs...
        }
    },
    content = {
        // 列表高度由容器自动锁定，直接 fillMaxSize 即可
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(50) { Text("Item #$it") }
        }
    }
)
```

> `header` 插槽中 `.pin()` 和 `.sticky()` 均为可选：可只放 Banner、Banner + `.pin()`、Banner + `.sticky()`，或多个 `.sticky()` 依次纵向堆叠吸顶。

---

## 二、进阶用法：使用 `State + Modifier` 自由组合

当页面结构超出标准容器（如异形布局、多段联动）时，可不使用 `CollapsingHeaderLayout`，只需在 `rememberCollapsingHeaderState` 中传入 `maxOffset`（Dp），再挂载 `state.nestedScrollConnection` 与中层 `Modifier`：

```kotlin
val toolbarHeight = 48.dp
val bannerHeight = 220.dp
val tabBarHeight = 48.dp
val maxOffset = bannerHeight - toolbarHeight

val state = rememberCollapsingHeaderState(maxOffset = maxOffset)

Box(
    modifier = Modifier
        .fillMaxSize()
        .clipToBounds()
        .nestedScroll(state.nestedScrollConnection)
) {
    // 1. 列表：padding 锁定折叠态高度，collapsingOffset(initialOffset) 在展开态下移至 Header 下方
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = toolbarHeight + tabBarHeight)
            .collapsingOffset(state, initialOffset = maxOffset)
    ) {
        items(50) { Text("Item #$it") }
    }

    // 2. 视差 Banner
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .collapsingOffset(state)
            .clipToBounds()
            .collapsingDraggable()
    ) {
        Image(
            painter = painterResource(R.drawable.compose_bg_xiaozi),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .collapsingParallax(state, ratio = 0.5f, scaleDelta = 0.08f)
        )
    }

    // 3. 条件吸顶 TabBar：从 bannerHeight 位置随滑动上移，到达 toolbarHeight 后吸顶
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = bannerHeight)
            .height(tabBarHeight)
            .collapsingSticky(state, initialTop = bannerHeight, stickyTop = toolbarHeight)
            .collapsingDraggable()
    ) {
        // TabRow...
    }

    // 4. 常驻顶部导航栏
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(toolbarHeight)
            .graphicsLayer { alpha = state.progress }
    )
}
```

---

## 三、公开 API 说明

### 1. 状态：`CollapsingHeaderState`

通过工厂方法创建，内置 `rememberSaveable`，配置变更后自动恢复折叠进度：

```kotlin
@Composable
fun rememberCollapsingHeaderState(
    maxOffset: Dp = Dp.Unspecified // 配合 CollapsingHeaderLayout 使用时无需传入；自由组合时传入最大折叠距离
): CollapsingHeaderState
```

| 成员 | 类型 | 说明 |
| --- | --- | --- |
| `offsetPx` | `Float` | 当前偏移量（px），范围 `[-maxOffsetPx, 0f]`，`0f` 为完全展开，负值为向上折叠 |
| `maxOffsetPx` | `Float` | 最大可折叠距离（px） |
| `progress` | `Float` | 折叠进度，范围 `0f`（完全展开）~ `1f`（完全折叠） |
| `isCollapsed` | `Boolean` | 是否已完全折叠（内部已用 `derivedStateOf`，组合阶段直接读取也不会高频重组） |
| `isExpanded` | `Boolean` | 是否已完全展开（内部已用 `derivedStateOf`） |
| `nestedScrollConnection` | `NestedScrollConnection` | 嵌套滚动连接器（自由组合模式下挂载到外层容器） |
| `collapse(animationSpec)` | `suspend fun` | 动画折叠至 `progress = 1f` |
| `expand(animationSpec)` | `suspend fun` | 动画展开至 `progress = 0f` |
| `animateTo(targetProgress, animationSpec)` | `suspend fun` | 动画滚动至指定进度（`0f..1f`） |

---

### 2. 修饰符：`Modifier` 扩展（容器内外通用）

以下修饰符均在绘制阶段执行，参数统一使用 `Dp`，可挂载在任意层级节点上：

| 修饰符 | 参数说明 | 作用 |
| --- | --- | --- |
| `Modifier.collapsingDraggable()` | 无 | 让非滚动区域（如 Banner、TabBar）支持垂直拖拽与 Fling 惯性联动；支持同时挂载在多个节点上 |
| `Modifier.collapsingOffset(state, initialOffset)` | `initialOffset: Dp = 0.dp` | 1:1 跟随折叠位移（`translationY = initialOffset + offsetPx`），多用于自由组合模式 |
| `Modifier.collapsingParallax(state, ratio, scaleDelta, reverse)` | `ratio = 0.5f`（视差系数 `0f..1f`）<br>`scaleDelta = 0f`（缩放增量）<br>`reverse = true`（外层已 1:1 上移时选 `true` 做反向补偿；外层未移动时选 `false`） | 背景图视差滚动与微缩放 |
| `Modifier.collapsingSticky(state, initialTop, stickyTop)` | `initialTop: Dp`（初始顶部位置）<br>`stickyTop: Dp = 0.dp`（吸顶停靠位置） | 条件吸顶，自由组合模式下让元素滑到指定位置后停住 |
| `Modifier.collapsingFadeOut(state, startProgress, endProgress)` | `startProgress = 0f`, `endProgress = 0.7f` | 随折叠进度从 `1f` 渐隐至 `0f` |
| `Modifier.collapsingFadeIn(state, startProgress, endProgress)` | `startProgress = 0.7f`, `endProgress = 1f` | 随折叠进度从 `0f` 渐现至 `1f` |

---

### 3. 容器：`CollapsingHeaderLayout` & `CollapsingHeaderScope`

```kotlin
@Composable
fun CollapsingHeaderLayout(
    modifier: Modifier = Modifier,
    state: CollapsingHeaderState = rememberCollapsingHeaderState(),
    clipToBounds: Boolean = true, // 默认裁剪溢出内容，防止非全屏场景折叠时遮挡上方 UI
    header: @Composable CollapsingHeaderScope.() -> Unit,
    content: @Composable () -> Unit
)
```

`CollapsingHeaderScope` 专属布局修饰符（**仅允许作用于 `header` 的直接子节点**）：

| 修饰符 | 作用 |
| --- | --- |
| `Modifier.pin()` | 顶部常驻吸顶：固定在 `y = 0` 最顶层，其高度计入折叠后的常驻高度 |
| `Modifier.sticky()` | 底部跟随吸顶：自动排在可折叠区正下方，随滑动上移直至紧贴 `.pin()` 下方吸顶 |

---

## 四、常见用法与注意事项

1. **监听折叠进度做副作用（如改状态栏图标颜色、展示百分比）**
   - 绘制层动效：直接在 `graphicsLayer { ... }` 内读取 `state.progress`（零重组）。
   - 副作用 / 文本展示：使用 `snapshotFlow` + `distinctUntilChanged()`，避免每帧触发重组：
     ```kotlin
     LaunchedEffect(state) {
         snapshotFlow { state.progress > 0.5f }
             .distinctUntilChanged()
             .collect { isDarkStatusBar -> /* 更新状态栏等 */ }
     }
     ```
2. **编程式展开 / 折叠**
   ```kotlin
   val scope = rememberCoroutineScope()
   Button(onClick = {
       scope.launch {
           if (state.isCollapsed) state.expand() else state.collapse()
       }
   }) {
       Text(if (state.isCollapsed) "展开" else "折叠")
   }
   ```
3. **有限高度约束**：`CollapsingHeaderLayout` 必须在有限高度的父容器内使用（如 `Modifier.fillMaxSize()` 或明确高度），不能直接放在可无限延伸的 `verticalScroll` 内部。
4. **作用域限制**：`.pin()` 与 `.sticky()` 标注了 `@LayoutScopeMarker`，只能直接写在 `header = { ... }` 的顶层子组件上，不可写在嵌套的 `Box`/`Row` 内部。
5. **完整参考示例**：
   - 容器封装示例：`demo/CollapsingLayoutDemoScreen.kt`
   - 自由组合示例：`demo/CollapsingModifierDemoScreen.kt`
