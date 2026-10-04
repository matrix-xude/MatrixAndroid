package com.xxd.compose.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/**
 *    author : xxd
 *    date   : 2026/10/3
 *    desc   : Compose Layout 阶段常用的 API 测试与范例
 *             涵盖：
 *             1. Modifier.layout 直接调用 (基线对齐、跨越父布局约束、place 系列方法区别)
 *             2. 自定义 Layout Composable (单 Content 流式布局、多 Slot 独立测量布局)
 *             3. 自定义 MeasurePolicy (策略封装与 Intrinsic 固有特性尺寸测量)
 *             4. SubcomposeLayout (延迟/条件/动态测量)
 *             5. ParentDataModifier & layoutId (父子布局通信与组件标识)
 *             6. AlignmentLine & 布局位置/尺寸监听 (自定义对齐线、onGloballyPositioned、onSizeChanged)
 */

@Composable
fun LayoutAPIDemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Compose Layout 阶段常用 API 测试",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333)
        )

        // 1. Modifier.layout 直接调用
        ModifierLayoutSection()

        // 2. 自定义 Layout Composable
        CustomLayoutSection()

        // 3. 自定义 MeasurePolicy 与 Intrinsic 固有特性尺寸
        CustomPolicyAndIntrinsicSection()

        // 4. SubcomposeLayout 延迟/条件测量
        SubcomposeLayoutSection()

        // 5. ParentDataModifier 与 layoutId
        ParentDataAndLayoutIdSection()

        // 6. AlignmentLine 与 布局监听 API
        AlignmentAndObserverSection()
    }
}

// ============================================================================
// 1. Modifier.layout 直接调用：修改单组件测量与放置
// ============================================================================

/**
 * 自定义 Modifier: 调整第一条文本基线 (FirstBaseline) 到顶部的距离
 */
fun Modifier.firstBaselineToTop(
    firstBaselineToTop: Dp
): Modifier = this.layout { measurable, constraints ->
    // 1. 测量组件
    val placeable = measurable.measure(constraints)

    // 2. 检查并获取 FirstBaseline 位置
    check(placeable[FirstBaseline] != AlignmentLine.Unspecified) {
        "firstBaselineToTop 需要组件支持 FirstBaseline"
    }
    val firstBaseline = placeable[FirstBaseline]

    // 3. 计算实际顶部偏移与总高度
    val placeableY = firstBaselineToTop.roundToPx() - firstBaseline
    val height = placeable.height + placeableY

    // 4. 返回测量结果并放置
    layout(placeable.width, height) {
        // placeRelative 会在 RTL (从右到左) 布局下自动镜像 X 轴
        placeable.placeRelative(0, placeableY)
    }
}

/**
 * 自定义 Modifier: 忽略父布局约束，允许子项溢出显示并居中放置
 */
fun Modifier.unconstrainedOverflow(
    targetWidth: Dp,
    targetHeight: Dp
): Modifier = this.layout { measurable, _ ->
    val targetWidthPx = targetWidth.roundToPx()
    val targetHeightPx = targetHeight.roundToPx()

    // 忽略传入的父约束，传入固定尺寸约束
    val placeable = measurable.measure(Constraints.fixed(targetWidthPx, targetHeightPx))

    // 汇报给父布局的尺寸为固定展示尺寸，子项超出部分溢出显示
    val layoutWidth = 100.dp.roundToPx()
    val layoutHeight = 40.dp.roundToPx()

    layout(layoutWidth, layoutHeight) {
        // 居中放置溢出组件
        val x = (layoutWidth - placeable.width) / 2
        val y = (layoutHeight - placeable.height) / 2

        // placeWithLayer: 开辟独立 GPU 图层，位移/缩放/透明度变化时不会触发父布局与兄弟节点的重新测量/绘制
        placeable.placeWithLayer(x, y) {
            shadowElevation = 4.dp.toPx()
        }
    }
}

@Composable
private fun ModifierLayoutSection() {
    DemoCard(title = "1. Modifier.layout 直接调用") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "1.1 首行基线对齐 (firstBaselineToTop 32.dp):",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .background(Color(0xFFE3F2FD))
                    .border(1.dp, Color(0xFF2196F3))
            ) {
                Text(
                    text = "Text with FirstBaseline To Top",
                    modifier = Modifier.firstBaselineToTop(32.dp),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "1.2 忽略父约束溢出居中与 placeWithLayer 图层隔离:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .size(120.dp, 50.dp)
                    .background(Color(0xFFFFEBEE))
                    .border(1.dp, Color(0xFFE53935)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .unconstrainedOverflow(160.dp, 70.dp)
                        .background(Color(0xAAFFCDD2), shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("溢出 160x70dp", fontSize = 12.sp, color = Color(0xFFB71C1C))
                }
            }
        }
    }
}

// ============================================================================
// 2. 自定义 Layout Composable (单 Content 与 多 Slot)
// ============================================================================

/**
 * 范例 2.1: 自定义流式布局 (CustomFlowRow)
 */
@Composable
fun CustomFlowRow(
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 8.dp,
    verticalGap: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val horizontalGapPx = horizontalGap.roundToPx()
        val verticalGapPx = verticalGap.roundToPx()

        var currentLineWidth = 0
        var currentLineHeight = 0
        var totalHeight = 0
        var maxLineWidth = 0

        // 记录每个 placeable 及其坐标 (x, y)
        val itemPositions = mutableListOf<Triple<Placeable, Int, Int>>()

        measurables.forEach { measurable ->
            val placeable = measurable.measure(constraints)

            // 如果当前行放不下，换行
            if (currentLineWidth + placeable.width > constraints.maxWidth && currentLineWidth > 0) {
                totalHeight += currentLineHeight + verticalGapPx
                currentLineWidth = 0
                currentLineHeight = 0
            }

            val x = currentLineWidth
            val y = totalHeight
            itemPositions.add(Triple(placeable, x, y))

            currentLineWidth += placeable.width + horizontalGapPx
            currentLineHeight = maxOf(currentLineHeight, placeable.height)
            maxLineWidth = maxOf(maxLineWidth, currentLineWidth - horizontalGapPx)
        }

        totalHeight += currentLineHeight

        val layoutWidth = maxLineWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(layoutWidth, layoutHeight) {
            itemPositions.forEach { (placeable, x, y) ->
                placeable.placeRelative(x, y)
            }
        }
    }
}

/**
 * 范例 2.2: 多 Slot 布局 (Header + Body + Footer)
 * 测量顺序：先测量 Header 和 Footer，计算剩余高度约束后再测量 Body
 */
@Composable
fun MultiSlotHeaderFooterLayout(
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    body: @Composable () -> Unit
) {
    // 使用单个 content 结合 layoutId 区分不同 Slot
    Layout(
        content = {
            Box(Modifier.layoutId("header")) { header() }
            Box(Modifier.layoutId("footer")) { footer() }
            Box(Modifier.layoutId("body")) { body() }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val headerMeasurable = measurables.first { it.layoutId == "header" }
        val footerMeasurable = measurables.first { it.layoutId == "footer" }
        val bodyMeasurable = measurables.first { it.layoutId == "body" }

        // 1. 测量 Header
        val headerPlaceable = headerMeasurable.measure(
            constraints.copy(minHeight = 0)
        )

        // 2. 测量 Footer
        val footerPlaceable = footerMeasurable.measure(
            constraints.copy(minHeight = 0, maxHeight = (constraints.maxHeight - headerPlaceable.height).coerceAtLeast(0))
        )

        // 3. 计算剩余空间给 Body
        val remainingHeight = (constraints.maxHeight - headerPlaceable.height - footerPlaceable.height).coerceAtLeast(0)
        val bodyPlaceable = bodyMeasurable.measure(
            constraints.copy(minHeight = 0, maxHeight = remainingHeight)
        )

        val totalHeight = headerPlaceable.height + footerPlaceable.height + bodyPlaceable.height
        val totalWidth = maxOf(headerPlaceable.width, footerPlaceable.width, bodyPlaceable.width)

        layout(totalWidth, totalHeight) {
            headerPlaceable.placeRelative(0, 0)
            bodyPlaceable.placeRelative(0, headerPlaceable.height)
            footerPlaceable.placeRelative(0, headerPlaceable.height + bodyPlaceable.height)
        }
    }
}

@Composable
private fun CustomLayoutSection() {
    DemoCard(title = "2. 自定义 Layout Composable (单/多 Slot)") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "2.1 单 Content 流式标签布局 (CustomFlowRow):",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            CustomFlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9))
                    .padding(8.dp),
                horizontalGap = 6.dp,
                verticalGap = 6.dp
            ) {
                val tags = listOf("Jetpack", "Compose", "Layout 阶段", "Measure", "Placement", "Constraints", "Subcompose", "Intrinsic")
                tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF4CAF50), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(tag, color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "2.2 多 Slot (Header/Body/Footer 剩余高度约束分配):",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            MultiSlotHeaderFooterLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFFFF3E0))
                    .border(1.dp, Color(0xFFFFB74D)),
                header = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFF9800))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Header Slot (固定测量)", color = Color.White, fontSize = 12.sp)
                    }
                },
                footer = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF57C00))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Footer Slot (固定测量)", color = Color.White, fontSize = 12.sp)
                    }
                },
                body = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFE0B2))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Body Slot (获得剩余高度空间)", color = Color(0xFFE65100), fontSize = 13.sp)
                    }
                }
            )
        }
    }
}

// ============================================================================
// 3. 自定义 MeasurePolicy 与 Intrinsic 固有特性尺寸
// ============================================================================

/**
 * 独立的 MeasurePolicy 实现类，支持 Intrinsic 固有特性测量
 * 作用：计算子项最大固有宽度，配合 Modifier.width(IntrinsicSize.Max) 实现子项宽度自动对齐最宽者
 */
class EqualWidthColumnPolicy(private val spacingPx: Int) : MeasurePolicy {

    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val placeables = measurables.map { it.measure(constraints) }
        val maxWidth = placeables.maxOfOrNull { it.width } ?: 0
        val totalHeight = placeables.sumOf { it.height } + (placeables.size - 1).coerceAtLeast(0) * spacingPx

        return layout(
            width = maxWidth.coerceIn(constraints.minWidth, constraints.maxWidth),
            height = totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        ) {
            var y = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(0, y)
                y += placeable.height + spacingPx
            }
        }
    }

    // 重写 Intrinsic 测量，告知父布局在 Main Pass 之前的理想宽度
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int {
        return measurables.maxOfOrNull { it.maxIntrinsicWidth(height) } ?: 0
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int {
        return measurables.maxOfOrNull { it.minIntrinsicWidth(height) } ?: 0
    }
}

@Composable
fun EqualWidthColumn(
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val policy = remember(spacing, density) {
        EqualWidthColumnPolicy(with(density) { spacing.roundToPx() })
    }
    Layout(
        content = content,
        modifier = modifier,
        measurePolicy = policy
    )
}

@Composable
private fun CustomPolicyAndIntrinsicSection() {
    DemoCard(title = "3. 自定义 MeasurePolicy 与 Intrinsic 固有特性尺寸") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "3.1 固有特性测量 (IntrinsicSize.Max 使所有按钮宽度自动等宽对齐):",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            // 使用 Modifier.width(IntrinsicSize.Max)，布局会先询问 maxIntrinsicWidth，
            // 使得 EqualWidthColumn 的约束 width 被锁定为最长文本按钮的宽度，从而避免二次测量
            EqualWidthColumn(
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .background(Color(0xFFEDE7F6))
                    .padding(8.dp),
                spacing = 6.dp
            ) {
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text("短")
                }
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text("中等长度按钮")
                }
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text("超长文字内容的等宽按钮")
                }
            }
        }
    }
}

// ============================================================================
// 4. SubcomposeLayout (延迟与条件动态测量)
// ============================================================================

/**
 * 自适应溢出 Badge Row
 * 在 Layout 阶段逐个 subcompose 子项，如果超出 maxWidth 则停止 compose 剩余子项，
 * 并动态 subcompose 渲染 "+N" Badge 标识
 */
@Composable
fun SubcomposeAdaptiveRow(
    modifier: Modifier = Modifier,
    items: List<String>
) {
    SubcomposeLayout(modifier = modifier) { constraints ->
        val maxAvailableWidth = constraints.maxWidth
        val placeables = mutableListOf<Placeable>()
        var accumulatedWidth = 0
        var visibleCount = 0
        val badgeWidthEstimate = 50.dp.roundToPx()

        for (i in items.indices) {
            // 在 layout 阶段按需 subcompose 对应 index 的组件
            val itemMeasurables = subcompose("item_$i") {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF009688), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(items[i], color = Color.White, fontSize = 12.sp)
                }
            }
            val itemPlaceable = itemMeasurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))

            // 判断加上当前 item 是否会溢出（留出 Badge 预估宽度）
            val isLast = i == items.size - 1
            val neededWidth = accumulatedWidth + itemPlaceable.width + (if (isLast) 0 else badgeWidthEstimate)

            if (neededWidth <= maxAvailableWidth || i == 0) {
                placeables.add(itemPlaceable)
                accumulatedWidth += itemPlaceable.width + 6.dp.roundToPx()
                visibleCount++
            } else {
                // 超出限制，停止继续 subcompose 后续 item
                break
            }
        }

        // 如果有未展示的项，subcompose Badge 提示
        val remainingCount = items.size - visibleCount
        var badgePlaceable: Placeable? = null
        if (remainingCount > 0) {
            val badgeMeasurables = subcompose("badge_overflow") {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFF5722), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("+$remainingCount", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            badgePlaceable = badgeMeasurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        }

        val totalWidth = (accumulatedWidth + (badgePlaceable?.width ?: 0)).coerceAtMost(maxAvailableWidth)
        val maxHeight = maxOf(
            placeables.maxOfOrNull { it.height } ?: 0,
            badgePlaceable?.height ?: 0
        )

        layout(totalWidth, maxHeight) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, 0)
                x += placeable.width + 6.dp.roundToPx()
            }
            badgePlaceable?.placeRelative(x, 0)
        }
    }
}

@Composable
private fun SubcomposeLayoutSection() {
    DemoCard(title = "4. SubcomposeLayout 动态条件测量") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "4.1 容器宽度不足时，Layout 阶段按需 Compose 并自动计算 '+N' 溢出数:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            val items = remember {
                listOf("Android", "Kotlin", "Compose", "Navigation", "Coroutines", "Room", "Hilt", "DataStore")
            }

            Box(
                modifier = Modifier
                    .width(260.dp)
                    .background(Color(0xFFE0F2F1))
                    .padding(8.dp)
            ) {
                SubcomposeAdaptiveRow(items = items)
            }
        }
    }
}

// ============================================================================
// 5. ParentDataModifier 与 layoutId (父子通讯与标识)
// ============================================================================

/**
 * 自定义 ParentDataModifier，用于向父 CustomFlexRow 传递权重参数
 */
class FlexWeightParentData(val weight: Float) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any {
        return this@FlexWeightParentData
    }
}

fun Modifier.flexWeight(weight: Float): Modifier = this.then(FlexWeightParentData(weight))

@Composable
fun CustomFlexRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        // 1. 区分有权重的子项与固定尺寸子项
        val unweightedMeasurables = measurables.filter {
            (it.parentData as? FlexWeightParentData) == null
        }
        val weightedMeasurables = measurables.filter {
            (it.parentData as? FlexWeightParentData) != null
        }

        // 2. 先测量无权重项
        var occupiedWidth = 0
        val unweightedPlaceables = unweightedMeasurables.map { measurable ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0))
            occupiedWidth += placeable.width
            placeable
        }

        // 3. 计算剩余宽度，按权重比例分配给带 flexWeight 的项
        val remainingWidth = (constraints.maxWidth - occupiedWidth).coerceAtLeast(0)
        val totalWeight = weightedMeasurables.sumOf {
            ((it.parentData as? FlexWeightParentData)?.weight ?: 0f).toDouble()
        }.toFloat()

        val weightedPlaceables = weightedMeasurables.map { measurable ->
            val weight = (measurable.parentData as FlexWeightParentData).weight
            val childWidth = if (totalWeight > 0f) {
                (remainingWidth * (weight / totalWeight)).toInt()
            } else 0
            measurable.measure(Constraints.fixedWidth(childWidth))
        }

        val layoutHeight = maxOf(
            unweightedPlaceables.maxOfOrNull { it.height } ?: 0,
            weightedPlaceables.maxOfOrNull { it.height } ?: 0
        )

        // 4. 按原始顺序交替放置
        layout(constraints.maxWidth, layoutHeight) {
            var x = 0
            measurables.forEach { measurable ->
                val placeable = if ((measurable.parentData as? FlexWeightParentData) != null) {
                    weightedPlaceables[weightedMeasurables.indexOf(measurable)]
                } else {
                    unweightedPlaceables[unweightedMeasurables.indexOf(measurable)]
                }
                placeable.placeRelative(x, 0)
                x += placeable.width
            }
        }
    }
}

@Composable
private fun ParentDataAndLayoutIdSection() {
    DemoCard(title = "5. ParentDataModifier 与 layoutId 数据传递") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "5.1 自定义 flexWeight(Float) 通过 ParentDataModifier 向父布局传输权重:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            CustomFlexRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFFEFEBE9))
            ) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .background(Color(0xFF8D6E63)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("固定 60dp", color = Color.White, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .flexWeight(1f)
                        .background(Color(0xFFA1887F)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Weight 1f", color = Color.White, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .flexWeight(2f)
                        .background(Color(0xFF6D4C41)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Weight 2f", color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

// ============================================================================
// 6. AlignmentLine 与 布局监听 API (onGloballyPositioned, onSizeChanged)
// ============================================================================

/**
 * 自定义 HorizontalAlignmentLine (中心对齐线)
 */
val CustomCenterLine = HorizontalAlignmentLine { old, new -> max(old, new) }

/**
 * 为组件提供自定义 CustomCenterLine 对齐线的 Modifier 扩展
 */
fun Modifier.customCenterLine(lineProvider: (height: Int) -> Int = { it / 2 }): Modifier =
    this.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(
            width = placeable.width,
            height = placeable.height,
            alignmentLines = mapOf(CustomCenterLine to lineProvider(placeable.height))
        ) {
            placeable.placeRelative(0, 0)
        }
    }

/**
 * 使用 CustomCenterLine 在垂直方向对齐高度不同的组件
 */
@Composable
fun AlignmentLineDemoLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        // 解绑最小宽高约束，允许子组件按自身的 size 测量，防止被 fillMaxWidth 强制撑满
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }

        val centerLines = placeables.map { placeable ->
            val line = placeable[CustomCenterLine]
            if (line != AlignmentLine.Unspecified) line else placeable.height / 2
        }
        val maxCenterLine = centerLines.maxOrNull() ?: 0

        val totalWidth = placeables.sumOf { it.width }
        val totalHeight = placeables.mapIndexed { index, placeable ->
            (maxCenterLine - centerLines[index]) + placeable.height
        }.maxOrNull() ?: 0

        layout(totalWidth, totalHeight, alignmentLines = mapOf(CustomCenterLine to maxCenterLine)) {
            var x = 0
            placeables.forEachIndexed { index, placeable ->
                val line = centerLines[index]
                val y = maxCenterLine - line
                placeable.placeRelative(x, y)
                x += placeable.width
            }
        }
    }
}

@Composable
private fun AlignmentAndObserverSection() {
    var itemSize by remember { mutableStateOf(IntSize.Zero) }
    var itemPositionInRoot by remember { mutableStateOf("未获取") }

    DemoCard(title = "6. AlignmentLine 与 布局位置/尺寸监听") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "6.1 自定义 AlignmentLine (CustomCenterLine 垂直居中轴对齐):",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            AlignmentLineDemoLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3E5F5))
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp, 30.dp)
                        .customCenterLine { height -> height / 2 }
                        .background(Color(0xFFAB47BC)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("30dp", color = Color.White, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(80.dp, 50.dp)
                        .customCenterLine { height -> height / 2 }
                        .background(Color(0xFF8E24AA)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("50dp", color = Color.White, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "6.2 onSizeChanged & onGloballyPositioned 实时测量监听:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE1F5FE))
                    .padding(12.dp)
                    .onSizeChanged { size ->
                        // 仅在 Layout 阶段计算完尺寸后回调，不会触发 Recomposition 循环
                        itemSize = size
                    }
                    .onGloballyPositioned { coordinates ->
                        // 获取屏幕/Root 窗口中的坐标位置
                        val position = coordinates.positionInRoot()
                        itemPositionInRoot = "X: ${position.x.toInt()}, Y: ${position.y.toInt()}"
                    }
            ) {
                Column {
                    Text("onSizeChanged 计算尺寸: ${itemSize.width} x ${itemSize.height} px", fontSize = 12.sp)
                    Text("onGloballyPositioned 窗口坐标: $itemPositionInRoot", fontSize = 12.sp)
                }
            }
        }
    }
}

// ============================================================================
// 辅助 UI 封装组件与 Preview
// ============================================================================

@Composable
private fun DemoCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1565C0)
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 1200)
@Composable
fun LayoutAPIDemoScreenPreview() {
    MaterialTheme {
        LayoutAPIDemoScreen()
    }
}
