# Compose 组件封装架构思考：从“黑盒容器”到“三层分层设计”
在 Android 传统 View 体系下，我们习惯了依赖重度封装的开源库（如 `BRVAH`、`SmartRefreshLayout`、`CoordinatorLayout`）。但在迁移到 Jetpack Compose 后，很多开发者会陷入两难：

1. **过度封装**：试图在 Compose 中复刻一个万能的 `SuperLayout`，把手势、测量、状态全部锁死在内部。结果稍微遇到定制需求（如异形视差、动态吸顶、双向联动），黑盒容器便寸步难行。
2. **缺乏封装**：在每个业务界面中重复书写数十行 `graphicsLayer { translationY = ... }` 和 `NestedScrollConnection`，样板代码泛滥且容易引发滑动冲突。

解决这一矛盾的核心，在于**理解 Compose 官方的“三层分层设计（Layered Architecture）”范式**。

### 一、 传统 View 模式 vs Compose 分层思想

+ **View 时代（代理与黑盒）**：

控件自带内部状态，外部难以观测和拦截。必须由一个父容器（`ViewGroup`）接管全部事件分发流程，内部维护数学映射，导致容器体积极其庞大。

+ **Compose 时代（行为积木与分层暴露）**：

UI 只是状态的函数映射。官方的哲学不是提供一个不可拆卸的整体，而是**把状态核心、行为声明与默认容器逐层拆解**。

```plain
┌────────────────────────────────────────────────────────┐
│  高层：开箱即用容器 (Convenience Layout)                │
│  例：CollapsingHeaderLayout / PullToRefreshBox / EasyList │
│  职责：声明式插槽装配、自动测量与约束推导                 │
└───────────────────────────┬────────────────────────────┘
                            │ 依赖组合
┌───────────────────────────▼────────────────────────────┐
│  中层：行为声明修饰符 (Modifier Extensions)             │
│  例：.collapseWith() / .collapsePinWhen() / .behavior() │
│  职责：语义化封装绘制变换（graphicsLayer）、手势派发     │
└───────────────────────────┬────────────────────────────┘
                            │ 驱动
┌───────────────────────────▼────────────────────────────┐
│  底层：状态与手势核心 (State & Math Engine)             │
│  例：CollapsingHeaderState / NestedScrollConnection    │
│  职责：纯粹的位移数值、物理衰减、多向手势消费逻辑       │
└────────────────────────────────────────────────────────┘
```

### 二、 三层架构的职责定义与边界

#### 1. 底层：状态与手势中枢（State & Connection）

+ **核心特征**：纯 Kotlin/Compose 状态对象，**零 UI 渲染**。
+ **主要职责**：
    - 持有核心响应式数据（如当前滚动偏移量 `offsetPx`、进度 `progress`、最大折叠区间）。
    - 封装 `NestedScrollConnection` 的 4 个阶段（`onPreScroll`、`onPostScroll`、`onPreFling`、`onPostFling`），精准定义谁先消费位移、谁后消费、如何拦截 Fling 惯性。
    - 容纳内部事件分发器（`NestedScrollDispatcher`）。
+ **设计原则**：只负责数学与状态流转，绝不直接调用 `@Composable` 函数。

#### 2. 中层：语义化行为修饰符（Modifier Extensions）

+ **核心特征**：挂载在任意组件上的独立扩展函数，**解耦具体容器**。
+ **主要职责**：
    - **绘制层隔离**：将底层的数值变化映射为 `graphicsLayer { translationY = ... }`，将重绘限制在 Render 节点，避免高频滑动引发全树重组（Recomposition）。
    - **手势注入**：封装 `draggable`、`pointerInput` 及物理衰减（`splineBasedDecay`），将非滚动区域的手势派发进嵌套滚动链条。
    - **消除业务样板代码**：为业务暴露 `.collapseWith(state)`、`.collapseParallax(state)`、`.collapsePinWhen(state)` 等语义明确的修饰符，业务调用者无需关心正负号反转或边界极值。

#### 3. 高层：预装配容器（Convenience Layout）

+ **核心特征**：开箱即用的组合式布局组件。
+ **主要职责**：
    - 利用 `SubcomposeLayout` 或多插槽 `Layout` 自动测量子节点高度，自动推导吸顶高度与最大折叠区间，免去外部手动计算。
    - 将中层的 Modifier 按照预设规则绑定到各插槽上。
    - 提供特定约束的 `Scope` 限制修饰符作用域。

### 三、 典型交互场景的套用范式

这种分层不是为单个折叠栏定制的，而是所有复杂手势交互的通用模板：

| **业务场景**                         | **底层 (State)**                                             | **中层 (Modifier)**                                          | **高层 (Layout)**                                            |
| ------------------------------------ | ------------------------------------------------------------ | ------------------------------------------------------------ | ------------------------------------------------------------ |
| **折叠吸顶栏 (Coordinator)**         | `CollapsingHeaderState`<br/> 处理列表与折叠栏的预消费/后消费。 | `.collapseWith()`<br/>、`.collapsePinWhen()`<br/>、`.collapsingHeaderBehavior()`<br/>。 | `CollapsingHeaderLayout`<br/> 自动测量 Header/Content 并布局。 |
| **跟随下移下拉刷新 (PullToRefresh)** | `FollowPullRefreshState`<br/> 在 `onPostScroll`<br/> 捕获 Overscroll，`onPreFling`<br/> 回弹。 | `.followPullTarget(state)`<br/>（列表跟随移动）、`.pullRefreshHeader(state)`<br/>。 | `FollowPullRefreshLayout`<br/> 将 Header 与列表纵向排列并托管手势。 |
| **列表状态与分页 (BRVAH 模式)**      | `snapshotFlow`<br/> + `derivedStateOf`<br/> 触底防抖状态计算。 | `LazyListScope.loadMoreFooter()`<br/>，按条件动态追加状态 Slot。 | `EasyLazyColumn`<br/> 默认绑定预加载与 Footer 状态展示。     |


### 四、 架构落地收益与工程权衡

#### 1. 规避“黑盒陷阱”，保障极致灵活性

当遇到标准页面时，业务开发直接调用**高层容器**，10 行代码完成装配；当遇到特殊页面（如多级联动折叠、横向视差背景、卡片嵌套刷新）时，业务开发直接丢弃高层容器，拿**中层 Modifier** 和**底层 State** 像搭积木一样自由组合，不需要重构底层核心。

#### 2. 保障渲染性能与规范统一

手势位移的数学边界和 `graphicsLayer` 逻辑全部收敛在底层和中层。团队成员即使对 Compose 的重组机制（Recomposition Loops）不熟悉，只要调用封装好的 Modifier，写出的代码就天然在绘制阶段执行，避免了在测量阶段频繁写入 MutableState 导致的掉帧问题。

#### 3. 架构演进与维护收敛

当嵌套滑动或 Fling 逻辑存在 Bug（如手势拉扯、边界打断）时，只需在底层 `State` 和中层 `Modifier` 中修复一次，高层容器与使用自由布局的所有业务界面会同时受益。

