package com.xxd.compose.ui.modifier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.common.util.toast.ToastUtil
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/10/5
 *    desc   : 展示手势检测的例子
 */

// 如果只需要捕获单次点击、双击、长按，以及手指 刚按下去 与 离开屏幕 的时机，使用 `detectTapGestures` 是最标准的方式：
@Composable
fun SimplePress() {
    Box(
        modifier = Modifier
            .size(120.dp)
            .background(Color.Blue)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        // 1. 手指按下时触发
                        println("按下位置: $offset")

                        // 等待手指抬起或手势取消
                        val released = tryAwaitRelease()
                        if (released) {
                            // 2. 正常抬起
                            println("手势正常抬起")
                        } else {
                            // 3. 被其他手势拦截或取消（如触发了外部滑动）
                            println("手势被取消")
                        }
                    },
                    onDoubleTap = { offset -> println("双击: $offset") },
                    onLongPress = { offset -> println("长按: $offset") },
                    onTap = { offset -> println("单击: $offset") }
                )
            }
    )
}

// 通用全向拖拽（包含拖拽开始、移动、结束与取消）
@Composable
fun SimpleDrag(count: Int) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    // 每次重组，都恢复Box位置
    LaunchedEffect(count) {
        offsetX = 0f
        offsetY = 0f
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(100.dp)
            .background(Color.Gray)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        println("拖拽开始: $offset")
                    },
                    onDragEnd = {
                        println("拖拽结束（手指抬起）")
                    },
                    onDragCancel = {
                        println("拖拽被取消")
                    },
                    onDrag = { change, dragAmount ->
                        // 消费事件，防止向外传递
                        change.consume()
                        // dragAmount 为当前帧的增量偏移量 (x, y)
                        println("拖拽中: $dragAmount")
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                )
            }
            .clickable{
                ToastUtil.showToast("哈哈")
            }
    )
}

// 高层单向拖拽（Modifier.draggable）,使用简单封装的API
@Composable
fun SimpleOneWayDrag() {
    var offsetX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .size(100.dp)
            .background(Color.Blue)
            .draggable(
                orientation = Orientation.Horizontal,
                // 这里用到了闭包更新机制，rememberUpdatedState
                state = rememberDraggableState { delta ->
                    offsetX += delta
                }
            )
    )
}

// 最底层原始事件循环（awaitPointerEventScope）
//当需要对每个触控点（多指操作、完全自定义的触控消费判定）进行帧级拦截时，可以直接使用 awaitPointerEventScope：
@Composable
fun SimpleRawDrag() {
    Box(
        modifier = Modifier
            .size(150.dp)
            .background(Color.Blue)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        // 协程挂起
                        val event = awaitPointerEvent()

                        // 遍历屏幕上每一根手指（无论是 1 根还是 5 根）
                        for (change in event.changes) {
                            val fingerId = change.id
                            val currentPos = change.position

                            when {
                                change.changedToDown() -> {
                                    println("手指按下: ID=$fingerId, 坐标=$currentPos")
                                }

                                change.pressed && change.positionChanged() -> {
                                    println("手指移动: ID=$fingerId, 偏移=${change.positionChange()}")
                                    change.consume()
                                }

                                change.changedToUp() -> {
                                    println("手指离开: ID=$fingerId")
                                }
                            }
                        }
                    }
                }
            }
    )
}

@Composable
fun TestSimpleDrag() {

    var count by remember { mutableIntStateOf(0) }

    // 多包裹一层，证明compose中offset可以突破父布局约束,并且默认不裁剪视图
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(60.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // .clipToBounds()   // 加上这一行才能裁剪超出父布局的视图
                .background(Color.Yellow),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "点击我复原:$count",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier
                    .background(
                        color = Color(0xFFFF2200),
                        shape = RoundedCornerShape(size = 5.dp)
                    )
                    .border(width = 2.dp, color = Color.Black, shape = RoundedCornerShape(size = 5.dp))
                    .clickable {
                        count++
                    }
                    .padding(8.dp)
                    .align(Alignment.TopStart)
            )
            SimpleDrag(count)
        }

    }

}

@Composable
fun GestureEntrance() {
    TestSimpleDrag()
}
