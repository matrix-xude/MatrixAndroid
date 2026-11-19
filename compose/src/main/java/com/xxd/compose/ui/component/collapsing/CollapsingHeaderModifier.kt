package com.xxd.compose.ui.component.collapsing

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScrollModifierNode
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 中层：语义化行为修饰符 (Modifier Extensions)
 *             统一采用 `collapsing...` 前缀、Dp 单位、纯绘制层执行（零重组），
 *             独立于具体容器，既可在 CollapsingHeaderLayout 内任意层级使用，也可脱离容器自由组合：
 *             1. collapsingDraggable()：将非滚动区域的垂直拖拽与 Fling 注入嵌套滚动链
 *             2. collapsingOffset()：1:1 跟随折叠位移
 *             3. collapsingParallax()：视差滚动与微缩放
 *             4. collapsingSticky()：滑到指定位置后吸顶固定（如大图下方的 TabBar）
 *             5. collapsingFadeOut() / collapsingFadeIn()：按折叠进度区间渐隐/渐现
 */

/**
 * 让非滚动区域（如 Header 背景图、吸顶栏）具备协同折叠的垂直拖拽与惯性 Fling 能力。
 * 每个挂载点持有独立的 [NestedScrollDispatcher] 与 Fling 协程，多元素同时使用互不干扰。
 */
fun Modifier.collapsingDraggable(): Modifier = this then CollapsingDraggableElement

private data object CollapsingDraggableElement :
    ModifierNodeElement<CollapsingDraggableNode>() {

    override fun create(): CollapsingDraggableNode = CollapsingDraggableNode()

    override fun update(node: CollapsingDraggableNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "collapsingDraggable"
    }
}

private class CollapsingDraggableNode : DelegatingNode() {
    // 每个修饰符节点拥有独立的 NestedScrollDispatcher，避免多元素挂载互相覆盖
    private val dispatcher = NestedScrollDispatcher()

    // 追踪当前运行的 Fling 协程任务，支持手指按下或节点卸载时打断动画
    private var flingJob: Job? = null

    init {
        delegate(
            nestedScrollModifierNode(
                connection = object : NestedScrollConnection {},
                dispatcher = dispatcher
            )
        )
        delegate(
            SuspendingPointerInputModifierNode {
                val velocityTracker = VelocityTracker()
                // 累加帧间 dragAmount 喂给 VelocityTracker，避免节点自身 graphicsLayer 平移影响局部坐标测速
                var accumulatedDragY = 0f

                detectVerticalDragGestures(
                    onDragStart = {
                        // 手指按下瞬间取消之前的 Fling 动画，避免手势冲突
                        flingJob?.cancel()
                        velocityTracker.resetTracking()
                        accumulatedDragY = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        accumulatedDragY += dragAmount
                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, accumulatedDragY))

                        // 1. 派发给 PreScroll 链条：
                        //    这里会自动触发父节点上的 nestedScrollConnection.onPreScroll
                        //    折叠 offset 的更新完全由父节点 Connection 统一完成！
                        val preConsumed = dispatcher.dispatchPreScroll(
                            Offset(0f, dragAmount),
                            NestedScrollSource.UserInput
                        )
                        val remaining = dragAmount - preConsumed.y

                        // 2. 本地消费（无，Header 本身不是 LazyColumn 这种自身需要消费的节点）

                        // 3. 把剩下的位移直接派发给 PostScroll：
                        //    父节点的 onPostScroll 会先看要不要消费；如果 Header 展开完毕，
                        //    父节点返回 Offset.Zero，多余位移自然顺着链路继续冒泡给外层的 PullToRefresh！
                        val postConsumed = dispatcher.dispatchPostScroll(
                            consumed = preConsumed,
                            available = Offset(0f, remaining),
                            source = NestedScrollSource.UserInput
                        )

                        if (abs(preConsumed.y + postConsumed.y) > 0f) {
                            change.consume()
                        }
                    },
                    onDragCancel = {
                        velocityTracker.resetTracking()
                    },
                    onDragEnd = {
                        val velocityY = velocityTracker.calculateVelocity().y
                        velocityTracker.resetTracking()
                        launchFling(velocityY)
                    }
                )
            }
        )
    }

    override fun onDetach() {
        flingJob?.cancel()
        super.onDetach()
    }

    private fun launchFling(velocity: Float) {
        val flingSpec = splineBasedDecay<Float>(requireDensity())
        flingJob?.cancel()
        flingJob = coroutineScope.launch {
            // 1. 询问父级是否预拦截初速度（如 PullToRefresh）
            val preConsumed = dispatcher.dispatchPreFling(Velocity(0f, velocity))
            val leftVelocity = velocity - preConsumed.y

            // 2. 自身处理剩余初速度
            if (abs(leftVelocity) > 100f) {
                var lastValue = 0f
                var remainingVelocity = 0f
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
                            source = NestedScrollSource.SideEffect
                        )
                        val remainingAfterPre = delta - preConsumedDelta.y

                        // 2. 派发 PostScroll（下滑展开在这里被消费！溢出量继续冒泡）
                        val postConsumedDelta = dispatcher.dispatchPostScroll(
                            consumed = preConsumedDelta,
                            available = Offset(0f, remainingAfterPre),
                            source = NestedScrollSource.SideEffect
                        )

                        // 3. 计算整条链路（Pre + Post）总共吃掉的位移
                        val totalConsumedY = preConsumedDelta.y + postConsumedDelta.y

                        // 4. 只有当 Pre 和 Post 统统都不吃（已折叠到极限或完全展开），记录剩余速度并提前终止动画
                        if (abs(totalConsumedY) < 0.01f && abs(delta) > 0.5f) {
                            remainingVelocity = this.velocity
                            cancel()
                        }
                    }
                } catch (_: CancellationException) {
                    // 动画正常结束或提前撞墙被取消
                }

                // 区分已消费速度与撞墙后的剩余速度，确保外层容器能继续承接未消耗完的惯性
                val consumedByFling = leftVelocity - remainingVelocity
                dispatcher.dispatchPostFling(
                    consumed = Velocity(0f, preConsumed.y + consumedByFling),
                    available = Velocity(0f, remainingVelocity)
                )
            } else {
                dispatcher.dispatchPostFling(
                    consumed = preConsumed,
                    available = Velocity(0f, leftVelocity)
                )
            }
        }
    }
}

/**
 * 1:1 跟随折叠位移（在绘制阶段执行，不触发重组与重新测量）。
 * 适用于脱离 [CollapsingHeaderLayout] 自由组合时，驱动 Header 或内容区域同步上移。
 *
 * @param state 折叠状态
 * @param initialOffset 初始视觉偏移量（Dp）。例如自由组合中列表已通过 padding 锁定吸顶后的高度时，
 *                      传入最大折叠高度可让列表在展开态正好位于 Header 下方、折叠态底部严丝合缝无留白
 */
fun Modifier.collapsingOffset(
    state: CollapsingHeaderState,
    initialOffset: Dp = 0.dp
): Modifier = graphicsLayer {
    translationY = initialOffset.toPx() + state.offsetPx
}

/**
 * 视差滚动与微缩放修饰符（在绘制阶段执行）。
 *
 * @param state 折叠状态
 * @param ratio 视差系数（0f ~ 1f）：当外层已 1:1 上移时，内部反向补偿 -offsetPx * ratio 实现经典视差效果；
 *              当独立使用（外层未移动）时，可配合 [reverse] = false 直接以 ratio 倍速上移
 * @param scaleDelta 折叠到 1f 时的缩放增量（例如 0.05f 表示放大至 1.05 倍）
 * @param reverse true 表示反向视差（适合放在已 1:1 上移的 Header 内部，如 CollapsingHeaderLayout 的 header 插槽）；
 *                false 表示同向慢速上移（适合放在未移动的独立容器内部）
 */
fun Modifier.collapsingParallax(
    state: CollapsingHeaderState,
    ratio: Float = 0.5f,
    scaleDelta: Float = 0f,
    reverse: Boolean = true
): Modifier = graphicsLayer {
    val safeRatio = ratio.coerceIn(0f, 1f)
    translationY = if (reverse) {
        -state.offsetPx * safeRatio
    } else {
        state.offsetPx * safeRatio
    }
    if (scaleDelta != 0f) {
        val scale = 1f + state.progress * scaleDelta
        scaleX = scale
        scaleY = scale
    }
}

/**
 * 条件吸顶修饰符（在绘制阶段执行）：
 * 元素初始位于 [initialTop]，随折叠 1:1 上移，到达 [stickyTop] 后停住吸顶。
 * 典型场景：自由组合模式下位于大图下方的 TabBar，初始在 Banner 底部，上滑到导航栏下方后吸顶常驻。
 *
 * 注：若使用 [CollapsingHeaderLayout] 顶部常驻导航栏，请直接使用其作用域内的 `Modifier.pin()`。
 */
fun Modifier.collapsingSticky(
    state: CollapsingHeaderState,
    initialTop: Dp,
    stickyTop: Dp = 0.dp
): Modifier = graphicsLayer {
    val minTranslation = (stickyTop.toPx() - initialTop.toPx()).coerceAtMost(0f)
    translationY = state.offsetPx.coerceAtLeast(minTranslation)
}

/**
 * 随折叠进度渐隐（alpha: 1f -> 0f，在绘制阶段执行）。
 *
 * @param startProgress 开始渐隐的进度阈值（默认 0f）
 * @param endProgress 完全透明的进度阈值（默认 0.7f）
 */
fun Modifier.collapsingFadeOut(
    state: CollapsingHeaderState,
    startProgress: Float = 0f,
    endProgress: Float = 0.7f
): Modifier = graphicsLayer {
    val range = (endProgress - startProgress).coerceAtLeast(0.001f)
    val fraction = ((state.progress - startProgress) / range).coerceIn(0f, 1f)
    alpha = 1f - fraction
}

/**
 * 随折叠进度渐现（alpha: 0f -> 1f，在绘制阶段执行）。
 *
 * @param startProgress 开始浮现的进度阈值（默认 0.7f）
 * @param endProgress 完全不透明的进度阈值（默认 1f）
 */
fun Modifier.collapsingFadeIn(
    state: CollapsingHeaderState,
    startProgress: Float = 0.7f,
    endProgress: Float = 1f
): Modifier = graphicsLayer {
    val range = (endProgress - startProgress).coerceAtLeast(0.001f)
    alpha = ((state.progress - startProgress) / range).coerceIn(0f, 1f)
}
