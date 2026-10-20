package com.xxd.compose.ui.modifier.nest

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 自定义类似 CoordinateLayout 的支持嵌套滑动的效果
 *      附带功能：
 *      1. 支持嵌套滑动的Behave
 *      2. 吸顶、视差等效果(可扩展)
 */


// ==========================================
// 1. 数据结构与 State 抽离（状态提升，解耦测量）
// ==========================================

// ParentData
data class CollapsingChildData(
    val isPinned: Boolean = false, // 是否常驻吸顶
)

@Stable
class CollapsingHeaderState {
    var headerOffsetPx by mutableFloatStateOf(0f)
        private set

    var maxScrollOffsetPx by mutableFloatStateOf(0f)
        internal set

    var minHeaderHeightPx by mutableFloatStateOf(0f)
        internal set

    val progress: Float
        get() = if (maxScrollOffsetPx > 0f) (-headerOffsetPx / maxScrollOffsetPx).coerceIn(0f, 1f) else 0f

    fun updateOffset(delta: Float): Float {
        val prev = headerOffsetPx
        headerOffsetPx = (headerOffsetPx + delta).coerceIn(-maxScrollOffsetPx, 0f)
        return headerOffsetPx - prev
    }
}

// ==========================================
// 2. CollapsingHeaderScope 接口与实现（限制修饰符作用域，类似 RowScope）
// ==========================================
interface CollapsingHeaderScope {

    /**
     * 让外部元素具备协同折叠手势能力
     * 挂载在 Header 中的特定元素（如背景图、可拖拽区域）上，将手势拖拽位移与惯性注入嵌套滚动链
     */
    @Composable
    fun Modifier.collapsingHeaderBehavior(): Modifier

    /** 吸顶常驻：该元素固定在顶部，且容器会将所有吸顶元素的最大高度自动作为折叠吸顶常驻高度 */
    fun Modifier.pin(): Modifier

}

private class CollapsingHeaderScopeImpl(
    private val dispatcher: NestedScrollDispatcher,
    private val coroutineScope: CoroutineScope,
    private val flingSpec: DecayAnimationSpec<Float> // 注入物理衰减规范
) : CollapsingHeaderScope {

    // 追踪当前运行的 Fling 协程任务，支持手指按下时打断动画
    private var flingJob: Job? = null

    override fun Modifier.pin(): Modifier {
        return this then (CollapsingParentDataElement(CollapsingChildData(isPinned = true)))
    }

    @Composable
    override fun Modifier.collapsingHeaderBehavior(): Modifier {
        return this
            .nestedScroll(
                connection = remember { object : NestedScrollConnection {} },
                dispatcher = dispatcher
            )
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    // 1. 派发给 PreScroll 链条：
                    //    这里会自动触发父节点 Layout 上的 nestedScrollConnection.onPreScroll
                    //    折叠 offset 的更新完全由父节点 Connection 统一完成！
                    val preConsumed = dispatcher.dispatchPreScroll(Offset(0f, delta), NestedScrollSource.UserInput)
                    val remaining = delta - preConsumed.y

                    // 2. 本地消费（无，Header本身不是LazyColumn这种自身需要消费的节点）

                    // 3. 把剩下的位移直接派发给 PostScroll：
                    //    父节点的 onPostScroll 会先看要不要消费；如果 Header 展开完毕，
                    //    父节点返回 Offset.Zero，多余位移自然顺着链路继续冒泡给外层的 PullToRefresh！
                    dispatcher.dispatchPostScroll(
                        consumed = preConsumed,
                        available = Offset(0f, remaining),
                        source = NestedScrollSource.UserInput
                    )
                },
                onDragStarted = {
                    // 手指按下瞬间取消之前的 Fling 动画，避免手势冲突
                    flingJob?.cancel()
                },
                onDragStopped = { velocity ->
                    flingJob = coroutineScope.launch {
                        // 1. 询问父级是否预拦截初速度（如 PullToRefresh）
                        val preConsumed = dispatcher.dispatchPreFling(Velocity(0f, velocity))
                        val leftVelocity = velocity - preConsumed.y

                        // 2. 自身处理剩余初速度
                        if (abs(leftVelocity) > 100f) {
                            var lastValue = 0f
                            val animatable = Animatable(0f)

                            try {
                                animatable.animateDecay(
                                    initialVelocity = leftVelocity,
                                    animationSpec = flingSpec
                                ) {
                                    val delta = value - lastValue
                                    lastValue = value

                                    // 1. 派发 PreScroll（上滑折叠在这里被消费）
                                    val preConsumedDelta = dispatcher.dispatchPreScroll(
                                        available = Offset(0f, delta),
                                        source = NestedScrollSource.Fling
                                    )
                                    val remainingAfterPre = delta - preConsumedDelta.y

                                    // 2. 派发 PostScroll（下滑展开在这里被消费！溢出量继续冒泡）
                                    val postConsumedDelta = dispatcher.dispatchPostScroll(
                                        consumed = preConsumedDelta,
                                        available = Offset(0f, remainingAfterPre),
                                        source = NestedScrollSource.Fling
                                    )

                                    // 3. 计算整条链路（Pre + Post）总共吃掉的位移
                                    val totalConsumedY = preConsumedDelta.y + postConsumedDelta.y

                                    // 4. 只有当 Pre 和 Post 统统都不吃（已折叠到极限或完全展开），遇到边界无人消费且还有位移，提前终止动画
                                    if (abs(totalConsumedY) < 0.01f && abs(delta) > 0.5f) {
                                        cancel()
                                    }
                                }
                            } catch (_: CancellationException) {
                                // 动画正常结束或提前撞墙被取消
                            }

                            // 3. 消化剩余速度，避免引发 Overscroll 异常弹跳
                            dispatcher.dispatchPostFling(
                                consumed = Velocity(0f, leftVelocity),
                                available = Velocity.Zero
                            )
                        } else {
                            dispatcher.dispatchPostFling(
                                consumed = preConsumed,
                                available = Velocity.Zero
                            )
                        }
                    }
                }
            )
    }
}

// 实现 ParentDataModifier
private class CollapsingParentDataElement(val data: CollapsingChildData) : ParentDataModifier {

    override fun Density.modifyParentData(parentData: Any?): Any? {
        // 如果外部链式调用了多个修饰符，可以在这里做 merge；单个直接返回
        val current = parentData as? CollapsingChildData ?: CollapsingChildData()
        return current.copy(
            isPinned = data.isPinned || current.isPinned,
        )
    }
}

// ==========================================
// 3. CollapsingHeaderLayout 主容器
// ==========================================
/**
 * 仿 CoordinatorLayout 折叠布局
 *
 * @param onProgressChange header折叠进度回调: (offsetPx: 负数偏移量, progress: 0f展开 -> 1f完全折叠)
 * @param state 折叠逻辑封装进独立的 CollapsingHeaderState，测量 Lambda 内部直接修改 minHeaderHeightPx
 *              会违反 Compose “Measure/Layout 阶段不建议写入 UI State” 的规则，容易引发额外帧调度与不可控重组
 * @param header 头部插槽 , 其中的子节点按照Box的方式布局
 *               提供 CollapsingHeaderScope，支持 .pin() 和 .parallax()）
 * @param content 内容插槽（通常为 LazyColumn 等滚动列表）
 */
@Composable
fun CollapsingHeaderLayout(
    modifier: Modifier = Modifier,
    state: CollapsingHeaderState = remember { CollapsingHeaderState() },
    onProgressChange: ((offsetPx: Float, progress: Float) -> Unit)? = null,
    header: @Composable CollapsingHeaderScope.() -> Unit,
    content: @Composable () -> Unit
) {
    // 核心状态管理
    val currentOnProgressChange by rememberUpdatedState(onProgressChange)

    val coroutineScope = rememberCoroutineScope()
    val headerDispatcher = remember { NestedScrollDispatcher() }
    // 获取系统默认的样条曲线衰减模型（基于当前屏幕密度 Density）
    val density = LocalDensity.current
    val flingSpec = remember(density) { splineBasedDecay<Float>(density) }
    // 构造作用域实例
    val headerScope = remember(headerDispatcher, coroutineScope, flingSpec) {
        CollapsingHeaderScopeImpl(
            dispatcher = headerDispatcher,
            coroutineScope = coroutineScope,
            flingSpec = flingSpec
        )
    }

    // 消费NestScroll
    val nestedScrollConnection = remember(state) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                // 手指向上推：Header 优先折叠
                return if (delta < 0f && state.headerOffsetPx > -state.maxScrollOffsetPx) {
                    val consumedY = state.updateOffset(delta)
                    currentOnProgressChange?.invoke(state.headerOffsetPx, state.progress)
                    Offset(0f, consumedY)
                } else {
                    Offset.Zero
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = available.y
                // 手指下拉：Content 滚到顶后再展开 Header
                return if (delta > 0f && state.headerOffsetPx < 0f) {
                    val consumedY = state.updateOffset(delta)
                    currentOnProgressChange?.invoke(state.headerOffsetPx, state.progress)
                    Offset(0f, consumedY)
                } else {
                    Offset.Zero // 完全展开后彻底放行，由外层下拉刷新等组件消费
                }
            }
        }
    }

    // 多插槽 Layout：header 不加任何外层包裹，直接拍平进入插槽
    Layout(
        contents = listOf(
            { headerScope.header() },
            content
        ),
        modifier = modifier.nestedScroll(nestedScrollConnection)
    ) { (headerMeasurables, contentMeasurables), constraints ->

        // 强契约校验：必须在有限高度容器内运行
        check(constraints.hasBoundedHeight) {
            "CollapsingHeaderLayout requires a bounded height to calculate collapsing ranges."
        }

        // 1. 测量 Header 子节点并动态提取 minHeaderHeight
        val headerPlaceables = headerMeasurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val headerHeight = headerPlaceables.maxOfOrNull { it.height } ?: 0

        // 计算常驻吸顶高度与最大折叠距离（直接更新 State 内部属性，无需触发整体重组）
        val pinnedHeight = headerMeasurables
            .zip(headerPlaceables)
            .filter { (measurable, _) ->
                (measurable.parentData as? CollapsingChildData)?.isPinned == true
            }
            .maxOfOrNull { (_, placeable) -> placeable.height }
            ?.toFloat() ?: 0f

        state.minHeaderHeightPx = pinnedHeight
        state.maxScrollOffsetPx = (headerHeight - pinnedHeight).coerceAtLeast(0f)

        // 2. 测量 Content：高度固定为 (父容器高度 - 吸顶常数高度), 必须这样设置，否则当Content 是LazyColumn时，底部的条目可能展示不到屏幕上
        val contentHeight = (constraints.maxHeight - pinnedHeight.roundToInt()).coerceAtLeast(0)
        val contentConstraints = constraints.copy(
            minHeight = contentHeight,
            maxHeight = contentHeight
        )
        val contentPlaceables = contentMeasurables.map { it.measure(contentConstraints) }

        // 3. 摆放阶段
        layout(constraints.maxWidth, constraints.maxHeight) {
            // 放置 Content
            contentPlaceables.forEach { placeable ->
                placeable.placeRelativeWithLayer(x = 0, y = headerHeight) {
                    // 读取 state.headerOffsetPx 仅在绘制阶段生效，滑动时不触发重新 Measure / Layout
                    translationY = state.headerOffsetPx
                }
            }

            // 放置 Header 元素
            headerMeasurables.zip(headerPlaceables).forEach { (measurable, placeable) ->
                val childData = measurable.parentData as? CollapsingChildData
                val isPinned = childData?.isPinned == true

                placeable.placeRelativeWithLayer(x = 0, y = 0) {
                    // 读取 state.headerOffsetPx 仅在绘制阶段生效，滑动时不触发重新 Measure / Layout
                    translationY = when {
                        isPinned -> 0f // 吸顶元素：始终固定在顶部
                        else -> state.headerOffsetPx // 普通元素: 1:1 折叠，跟随整体上移
                    }
                }
            }
        }
    }
}