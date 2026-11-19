package com.xxd.compose.ui.component.collapsing

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 底层：状态与手势核心 (State & Connection)
 *             纯 Kotlin/Compose 状态对象，零 UI 渲染：
 *             1. 持有折叠位移、最大折叠距离、折叠进度等最小正交响应式状态
 *             2. 收拢 NestedScrollConnection，支持高层 Layout 与中层 Modifier 自由复用
 *             3. 遵循官方 Compose 状态设计：不接受外部回调，直接通过 Snapshot 状态或 snapshotFlow 观察
 */

/**
 * 创建并记住 [CollapsingHeaderState]，支持配置变更后自动恢复折叠进度。
 *
 * @param maxOffset 最大可折叠距离（Dp）。
 *                  - 配合 [CollapsingHeaderLayout] 使用时保持默认 [Dp.Unspecified]，由容器自动测量推导；
 *                  - 脱离容器使用中层 Modifier 自由组合时，直接传入明确的最大折叠高度（如 `172.dp`），
 *                    内部自动完成密度换算与边界同步，无需外部接触 px 与内部更新方法。
 */
@Composable
fun rememberCollapsingHeaderState(
    maxOffset: Dp = Dp.Unspecified
): CollapsingHeaderState {
    val maxOffsetPx = if (maxOffset.isSpecified) {
        with(LocalDensity.current) { maxOffset.toPx().coerceAtLeast(0f) }
    } else {
        0f
    }

    val state = rememberSaveable(saver = CollapsingHeaderState.Saver) {
        CollapsingHeaderState(
            initialOffsetPx = 0f,
            initialMaxOffsetPx = maxOffsetPx
        )
    }

    // 自由组合模式下（传入了明确的 maxOffset），密度或高度变化时自动同步最大折叠距离
    if (maxOffset.isSpecified) {
        SideEffect {
            state.updateMaxOffset(maxOffsetPx)
        }
    }

    return state
}

@Stable
class CollapsingHeaderState internal constructor(
    initialOffsetPx: Float = 0f,
    initialMaxOffsetPx: Float = 0f
) {
    /** 当前头部偏移量（px，范围：[-maxOffsetPx, 0f]，0f 表示完全展开，负值表示向上折叠） */
    var offsetPx by mutableFloatStateOf(
        initialOffsetPx.coerceIn(-initialMaxOffsetPx.coerceAtLeast(0f), 0f)
    )
        private set

    /** 最大可折叠距离（px） */
    var maxOffsetPx by mutableFloatStateOf(initialMaxOffsetPx.coerceAtLeast(0f))
        private set

    /** 折叠进度：0f 表示完全展开，1f 表示完全折叠。可直接于绘制阶段读取或通过 snapshotFlow 监听 */
    val progress: Float
        get() = if (maxOffsetPx > 0f) (-offsetPx / maxOffsetPx).coerceIn(0f, 1f) else 0f

    /**
     * 是否已完全折叠。
     * 使用 derivedStateOf 将高频变动的 offsetPx 收敛为低频布尔值，
     * 避免 Composable 在组合阶段读取该属性时随滑动每帧触发重组。
     */
    val isCollapsed: Boolean by derivedStateOf {
        maxOffsetPx > 0f && offsetPx <= -maxOffsetPx + 0.5f
    }

    /**
     * 是否已完全展开（同上，通过 derivedStateOf 避免高频重组）。
     */
    val isExpanded: Boolean by derivedStateOf {
        offsetPx >= -0.5f
    }

    // 互斥锁：确保并发调用 collapse()/expand()/animateTo() 时后者能安全打断前者
    private val scrollMutex = MutatorMutex()

    /**
     * 嵌套滚动连接器：可由 [CollapsingHeaderLayout] 自动绑定，
     * 也可在自由组合场景中直接通过 `Modifier.nestedScroll(state.nestedScrollConnection)` 挂载。
     */
    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val delta = available.y
            // 手指向上推：Header 优先折叠
            return if (delta < 0f && offsetPx > -maxOffsetPx) {
                val consumedY = updateOffset(delta)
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
            return if (delta > 0f && offsetPx < 0f) {
                val consumedY = updateOffset(delta)
                Offset(0f, consumedY)
            } else {
                Offset.Zero // 完全展开后彻底放行，由外层下拉刷新等组件消费
            }
        }
    }

    /** 编程式完全折叠 Header */
    suspend fun collapse(animationSpec: AnimationSpec<Float> = spring()) {
        animateTo(targetProgress = 1f, animationSpec = animationSpec)
    }

    /** 编程式完全展开 Header */
    suspend fun expand(animationSpec: AnimationSpec<Float> = spring()) {
        animateTo(targetProgress = 0f, animationSpec = animationSpec)
    }

    /**
     * 动画滚动至指定折叠进度（0f 表示完全展开，1f 表示完全折叠）
     */
    suspend fun animateTo(
        targetProgress: Float,
        animationSpec: AnimationSpec<Float> = spring()
    ) {
        val clampedProgress = targetProgress.coerceIn(0f, 1f)
        val targetOffset = -maxOffsetPx * clampedProgress
        scrollMutex.mutate {
            animate(
                initialValue = offsetPx,
                targetValue = targetOffset,
                animationSpec = animationSpec
            ) { value, _ ->
                snapTo(value)
            }
        }
    }

    /**
     * 内部更新最大可折叠距离：
     * 1. 增加值变化守卫，避免无意义重复写入 Snapshot State
     * 2. 当最大折叠距离动态缩小时，自动重新裁剪 offsetPx 防止越界
     */
    internal fun updateMaxOffset(maxOffsetPx: Float) {
        val safeMax = maxOffsetPx.coerceAtLeast(0f)
        if (this.maxOffsetPx != safeMax) {
            this.maxOffsetPx = safeMax
        }
        val clamped = offsetPx.coerceIn(-safeMax, 0f)
        if (clamped != offsetPx) {
            offsetPx = clamped
        }
    }

    /** 内部按增量更新偏移量，返回实际消费的位移量（px） */
    internal fun updateOffset(delta: Float): Float {
        if (maxOffsetPx <= 0f) return 0f
        val prev = offsetPx
        val next = (offsetPx + delta).coerceIn(-maxOffsetPx, 0f)
        val consumed = next - prev
        if (consumed != 0f) {
            offsetPx = next
        }
        return consumed
    }

    private fun snapTo(targetOffsetPx: Float) {
        val next = targetOffsetPx.coerceIn(-maxOffsetPx, 0f)
        if (next != offsetPx) {
            offsetPx = next
        }
    }

    companion object {
        val Saver: Saver<CollapsingHeaderState, Any> = listSaver<CollapsingHeaderState, Float>(
            save = { listOf(it.offsetPx, it.maxOffsetPx) },
            restore = { saved ->
                CollapsingHeaderState(
                    initialOffsetPx = saved.getOrElse(0) { 0f },
                    initialMaxOffsetPx = saved.getOrElse(1) { 0f }
                )
            }
        )
    }
}
