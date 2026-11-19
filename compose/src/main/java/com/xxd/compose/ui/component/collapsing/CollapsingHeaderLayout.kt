package com.xxd.compose.ui.component.collapsing

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ParentDataModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Density

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 高层：预装配容器 (Convenience Layout)
 *             自定义类似 CoordinateLayout 的支持嵌套滑动的效果
 *      附带功能：
 *      1. 支持嵌套滑动拖拽与惯性（见 CollapsingHeaderExtensions.kt 中的 collapsingDraggable）
 *      2. 支持顶部常驻吸顶 (.pin) 与底部跟随吸顶 (.sticky)，以及视差、渐隐/渐现等效果
 *      3. 状态与手势核心已拆分为底层 CollapsingHeaderState，支持脱离本容器自由组合
 */

// ==========================================
// 1. 内部 ParentData 数据结构（基于 ModifierNodeElement，不对外暴露）
// ==========================================

/** Header 直接子节点在折叠容器中的布局角色 */
private enum class HeaderChildRole {
    Scrollable, // 默认：普通折叠区（如 Banner），叠放在 y = 0，1:1 随折叠移出
    Pinned,     // .pin()：顶部常驻区（如 Toolbar），叠放在 y = 0，始终不动
    Sticky,     // .sticky()：底部吸顶区（如 TabBar），紧接在可折叠区下方，滑到 Pinned 下方后吸顶
}

// ParentData
private data class CollapsingChildData(
    val role: HeaderChildRole = HeaderChildRole.Scrollable,
)

private data class CollapsingParentDataElement(
    val role: HeaderChildRole
) : ModifierNodeElement<CollapsingParentDataNode>() {

    override fun create(): CollapsingParentDataNode = CollapsingParentDataNode(role)

    override fun update(node: CollapsingParentDataNode) {
        node.role = role
    }

    override fun InspectorInfo.inspectableProperties() {
        name = when (role) {
            HeaderChildRole.Pinned -> "pin"
            HeaderChildRole.Sticky -> "sticky"
            HeaderChildRole.Scrollable -> "scrollable"
        }
    }
}

private class CollapsingParentDataNode(
    var role: HeaderChildRole
) : Modifier.Node(), ParentDataModifierNode {

    override fun Density.modifyParentData(parentData: Any?): Any {
        // 如果外部链式调用了多个修饰符，可以在这里做 merge；以当前明确声明的角色为准
        val current = parentData as? CollapsingChildData ?: CollapsingChildData()
        return current.copy(role = role)
    }
}

// ==========================================
// 2. CollapsingHeaderScope 接口与实现（限制修饰符作用域，类似 RowScope / BoxScope）
// ==========================================

/**
 * [CollapsingHeaderLayout] 的 header 插槽作用域。
 * 标注 [LayoutScopeMarker] 与 [Immutable]，确保 [pin] / [sticky] 仅能作用于 header 的直接子节点，
 * 防止误写在嵌套子组件上导致静默失效。
 */
@LayoutScopeMarker
@Immutable
interface CollapsingHeaderScope {

    /**
     * 顶部常驻吸顶：该直接子元素叠放在顶部 y = 0 始终固定不动，
     * 容器会将所有 pin 元素的最大高度自动计入折叠后的常驻吸顶高度（如透明/渐现导航栏 Toolbar）。
     */
    fun Modifier.pin(): Modifier

    /**
     * 底部跟随吸顶：该直接子元素自动排列在可折叠区域正下方（多个 sticky 元素按声明顺序依次纵向堆叠），
     * 随滑动 1:1 上移，到达 pin 区域正下方后自然停住吸顶（如 Banner 下方的 TabBar / 筛选栏）。
     */
    fun Modifier.sticky(): Modifier

}

private object CollapsingHeaderScopeImpl : CollapsingHeaderScope {

    override fun Modifier.pin(): Modifier {
        return this then CollapsingParentDataElement(role = HeaderChildRole.Pinned)
    }

    override fun Modifier.sticky(): Modifier {
        return this then CollapsingParentDataElement(role = HeaderChildRole.Sticky)
    }
}

// ==========================================
// 3. CollapsingHeaderLayout 主容器
// ==========================================
/**
 * 仿 CoordinatorLayout 折叠布局
 *
 * @param state 折叠状态与嵌套滚动核心，建议使用 [rememberCollapsingHeaderState] 创建
 * @param clipToBounds 是否裁剪超出容器边界的绘制内容（默认 true，避免折叠后的 Header 溢出顶部遮挡父级导航栏）
 * @param header 头部插槽，直接子节点按角色自动布局：
 *               - 默认（无修饰符）：可折叠区，叠放在顶部 y = 0，随折叠 1:1 上移
 *               - `.pin()`：顶部常驻吸顶区，始终固定在 y = 0 最顶层
 *               - `.sticky()`：底部跟随吸顶区，自动排在可折叠区下方，随折叠上移直至紧贴 `.pin()` 下方
 *               同时可自由搭配中层修饰符如 `.collapsingDraggable()`、`.collapsingParallax()` 等使用
 * @param content 内容插槽（通常为 LazyColumn 等滚动列表）
 */
@Composable
fun CollapsingHeaderLayout(
    modifier: Modifier = Modifier,
    state: CollapsingHeaderState = rememberCollapsingHeaderState(),
    clipToBounds: Boolean = true,
    header: @Composable CollapsingHeaderScope.() -> Unit,
    content: @Composable () -> Unit
) {
    val headerScope = remember { CollapsingHeaderScopeImpl }

    val layoutModifier = modifier
        .let { if (clipToBounds) it.clipToBounds() else it }
        .nestedScroll(state.nestedScrollConnection)

    // 多插槽 Layout：header 不加任何外层包裹，直接拍平进入插槽
    Layout(
        contents = listOf(
            { headerScope.header() },
            content
        ),
        modifier = layoutModifier
    ) { (headerMeasurables, contentMeasurables), constraints ->

        // 强契约校验：必须在有限高度容器内运行
        check(constraints.hasBoundedHeight) {
            "CollapsingHeaderLayout requires a bounded height to calculate collapsing ranges."
        }

        // 1. 测量 Header 子节点并按角色分组（Scrollable / Pinned / Sticky）
        val headerConstraints = constraints.copy(minHeight = 0)
        val scrollablePlaceables = mutableListOf<Placeable>()
        val pinnedPlaceables = mutableListOf<Placeable>()
        val stickyPlaceables = mutableListOf<Placeable>()

        headerMeasurables.forEach { measurable ->
            val placeable = measurable.measure(headerConstraints)
            when ((measurable.parentData as? CollapsingChildData)?.role ?: HeaderChildRole.Scrollable) {
                HeaderChildRole.Scrollable -> scrollablePlaceables.add(placeable)
                HeaderChildRole.Pinned -> pinnedPlaceables.add(placeable)
                HeaderChildRole.Sticky -> stickyPlaceables.add(placeable)
            }
        }

        // 2. 推导各区域高度与折叠区间：
        //    - baseHeight = max(H_scroll, H_pin)：可折叠区与顶部常驻区叠放在 0..baseHeight
        //    - stickyHeight = sum(H_sticky)：所有 sticky 元素依次紧贴在 baseHeight 下方
        //    - totalHeaderHeight = baseHeight + stickyHeight：展开态 Header 总高度
        //    - totalPinnedHeight = H_pin + stickyHeight：折叠态留在顶部的常驻总高度
        //    - maxOffsetPx = totalHeaderHeight - totalPinnedHeight = (baseHeight - H_pin).coerceAtLeast(0)
        val scrollableHeight = scrollablePlaceables.maxOfOrNull { it.height } ?: 0
        val pinnedHeight = pinnedPlaceables.maxOfOrNull { it.height } ?: 0
        val stickyHeight = stickyPlaceables.sumOf { it.height }

        val baseHeight = maxOf(scrollableHeight, pinnedHeight)
        val totalHeaderHeight = baseHeight + stickyHeight
        val totalPinnedHeight = pinnedHeight + stickyHeight

        // 通过内部 updateMaxOffset 统一收口更新：带值变化守卫与 offsetPx 越界裁剪
        state.updateMaxOffset((totalHeaderHeight - totalPinnedHeight).coerceAtLeast(0).toFloat())

        // 3. 测量 Content：高度固定为 (父容器高度 - 折叠态常驻总高度), 必须这样设置，否则当Content 是LazyColumn时，底部的条目可能展示不到屏幕上
        val contentHeight = (constraints.maxHeight - totalPinnedHeight).coerceAtLeast(0)
        val contentConstraints = constraints.copy(
            minHeight = contentHeight,
            maxHeight = contentHeight
        )
        val contentPlaceables = contentMeasurables.map { it.measure(contentConstraints) }

        // 4. 摆放阶段（按 Z 轴从底到顶：Content -> Scrollable -> Sticky -> Pinned）
        layout(constraints.maxWidth, constraints.maxHeight) {
            // 4.1 放置 Content（最底层）
            contentPlaceables.forEach { placeable ->
                placeable.placeRelativeWithLayer(x = 0, y = totalHeaderHeight) {
                    // 读取 state.offsetPx 仅在绘制阶段生效，滑动时不触发重新 Measure / Layout
                    translationY = state.offsetPx
                }
            }

            // 4.2 放置普通可折叠 Header 元素（1:1 跟随整体上移）
            scrollablePlaceables.forEach { placeable ->
                placeable.placeRelativeWithLayer(x = 0, y = 0) {
                    translationY = state.offsetPx
                }
            }

            // 4.3 放置底部跟随吸顶 Sticky 元素（依次排在 baseHeight 下方，随折叠上移直至恰好停在 pinnedHeight 下方）
            var stickyY = baseHeight
            stickyPlaceables.forEach { placeable ->
                val itemY = stickyY
                stickyY += placeable.height
                placeable.placeRelativeWithLayer(x = 0, y = itemY) {
                    translationY = state.offsetPx
                }
            }

            // 4.4 放置顶部常驻 Pinned 元素（最顶层，始终固定在顶部）
            pinnedPlaceables.forEach { placeable ->
                placeable.placeRelativeWithLayer(x = 0, y = 0) {
                    translationY = 0f
                }
            }
        }
    }
}
