package com.xxd.compose.ui.modifier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import com.xxd.common.util.toast.ToastUtil
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/10/6
 *    desc   : 自定义一个带拖拽效果+背景的Modifier.Node
 */


// 单独定义边距、背景的Modifier.Node
class MyBadgeNode(var color: Color, var cornerRadius: Dp, var padding: Dp) : Modifier.Node(),
    LayoutModifierNode,
    DrawModifierNode {


    // 测量阶段
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val paddingPx = padding.roundToPx()
        require(paddingPx > 0) { "padding must be positive" }

        val placeable = measurable.measure(constraints.offset(-paddingPx * 2, -paddingPx * 2))

        return layout(placeable.width + paddingPx * 2, placeable.height + paddingPx * 2) {
            placeable.place(paddingPx, paddingPx)
        }
    }

    // 绘制阶段
    override fun ContentDrawScope.draw() {
        val rPx = cornerRadius.toPx()
        val paddingPx = padding.roundToPx()
        // 把定义的边距也绘制上颜色
        drawRoundRect(
            color = color,
            topLeft = Offset(-paddingPx.toFloat(), -paddingPx.toFloat()),
            size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
            cornerRadius = CornerRadius(rPx, rPx)
        )

        // 必须调用画后续节点
        drawContent()
    }

    // 固有属性
    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int {
        return measurable.minIntrinsicHeight(width) + padding.roundToPx() * 2
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int {
        return measurable.minIntrinsicWidth(height) + padding.roundToPx() * 2
    }
}

// 单独定义拖拽的Modifier.Node,必须继承DelegatingNode()，否则没有delegate方法
class MyDraggableNode(var onDrag: (dragAmount: Offset) -> Unit) : DelegatingNode(), PointerInputModifierNode {

    // 使用 SuspendingPointerInputModifierNode 代理协程作用域下的手势检测
    private val pointerInputHandler = delegate(SuspendingPointerInputModifierNode {
        detectDragGestures { change, dragAmount ->
            // 必须消费掉，防止事件穿透
            change.consume()
            onDrag(dragAmount)
        }
    })

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        // 将点击事件发给代理类
        pointerInputHandler.onPointerEvent(pointerEvent, pass, bounds)
    }

    override fun onCancelPointerInput() {
        pointerInputHandler.onCancelPointerInput()
    }

    // 必要时候可以重设手势捕获协程（这里没有必要调用，重启协程是重开销）
    fun resetPointerInputHandler() {
        pointerInputHandler.resetPointerInputHandler()
    }
}

// 结合拖拽+徽章的Node
class MyDraggableBadgeNode(
    color: Color,
    cornerRadius: Dp,
    padding: Dp,
    onDrag: (dragAmount: Offset) -> Unit
) : DelegatingNode() {

    val drawNode = delegate(MyBadgeNode(color, cornerRadius, padding))
    // 注意 LayoutModifierNode不能多次代理
    // java.lang.IllegalStateException: Delegating to multiple LayoutModifierNodes without the delegating node implementing LayoutModifierNode itself is not allowed.
    // val d2 = delegate(MyBadgeNode(color, cornerRadius, padding))
    val draggableNode = delegate(MyDraggableNode(onDrag))

    // 提供给Element更新使用
    fun update(
        color: Color,
        cornerRadius: Dp,
        padding: Dp,
        onDrag: (dragAmount: Offset) -> Unit
    ) {
        var needsRemeasure = false
        var needsRedraw = false

        if (padding != drawNode.padding) {
            drawNode.padding = padding
            needsRemeasure = true
        }

        if (color != drawNode.color) {
            drawNode.color = color
            needsRedraw = true
        }

        if (cornerRadius != drawNode.cornerRadius) {
            drawNode.cornerRadius = cornerRadius
            needsRedraw = true
        }

        // 闭包直接重新赋值，基本无开销
        draggableNode.onDrag = onDrag

        if (needsRemeasure) {
            drawNode.invalidateMeasurement()
        } else if (needsRedraw) {
            drawNode.invalidateDraw()
        }
    }
}

// 重组时频繁创建的轻量 Value-Object，负责将最新状态同现存的 Node 进行同步
data class MyDraggableBadgeElement(
    val color: Color,
    val cornerRadius: Dp,
    val padding: Dp,
    val onDrag: (dragAmount: Offset) -> Unit
) : ModifierNodeElement<MyDraggableBadgeNode>() {

    override fun create(): MyDraggableBadgeNode {
        return MyDraggableBadgeNode(color, cornerRadius, padding, onDrag)
    }

    override fun update(node: MyDraggableBadgeNode) {
        node.update(color, cornerRadius, padding, onDrag)
    }
}

// 扩展函数给外部调用
fun Modifier.myDraggableBadge(
    color: Color = Color(0x22FF3300),
    cornerRadius: Dp = 5.dp,
    padding: Dp = 2.dp,
    onDrag: (dragAmount: Offset) -> Unit
): Modifier {
    return this then MyDraggableBadgeElement(color, cornerRadius, padding, onDrag)
}

@Composable
fun TestMyDraggableBadge() {

    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "当前偏移量：$offset",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier
                // 注意：offSet会修改Matrix，必须放在最上面，否则下面的click 与 myDraggableBadge 都不会找到正确的位置
                .offset {
                    IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
                }
                .clickable {
                    ToastUtil.showToast("我被点击了")
                }
                .padding(5.dp)
                .myDraggableBadge(padding = 10.dp) { dragAmount ->
                    offset += dragAmount
                }
        )
    }
}