package com.xxd.compose.ui.gesture

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.xxd.common.util.log.LogUtil
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/11/23
 *    desc   : 通过一个经典的手势冲突场景来演示三个阶段的配合：一个可横向拖拽的父容器，内部嵌套一个可点击的子按钮。
 *              父容器（Initial）：在事件到达子组件前提前观测，一旦横向滑动距离超过 touchSlop，立即 consume() 拦截事件，接管拖拽。
 *              子组件（Main + Final）：在 Main 阶段处理正常的按下与点击；在 Final 阶段检查事件最终是否被其他节点（如父容器）消费，一旦被拦截就立刻取消按压高亮态。
 */

@Composable
fun ThreePassGestureDemo() {
    var parentOffsetX by remember { mutableFloatStateOf(0f) }
    var isChildPressed by remember { mutableStateOf(false) }
    var clickCount by remember { mutableIntStateOf(0) }

    // 1. 父容器：在 Initial 阶段监听并按需拦截横向滑动
    Box(
        modifier = Modifier
            .offset { IntOffset(parentOffsetX.roundToInt(), 0) }
            .size(260.dp, 140.dp)
            .background(Color(0xFFE3F2FD), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    // 在 Initial 阶段先于子组件拿到 DOWN 事件，但不消费，放行给子组件
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial
                    )
                    var totalDragX = 0f
                    var isIntercepting = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break

                        if (change.changedToUpIgnoreConsumed()) {
                            // 如果已经处于拦截态，抬起时也消费掉，防止子组件误判为点击
                            if (isIntercepting) change.consume()
                            break
                        }

                        val dragX = change.positionChange().x
                        totalDragX += dragX

                        // 超过系统滑动阈值，正式拦截
                        if (!isIntercepting && abs(totalDragX) > touchSlop) {
                            isIntercepting = true
                        }

                        if (isIntercepting) {
                            parentOffsetX += dragX
                            // 核心：在 Initial 阶段打上消费标记，子组件在后续阶段就能感知到
                            change.consume()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 2. 子组件：Main 阶段处理点击，Final 阶段同步取消状态
        Box(
            modifier = Modifier
                .size(160.dp, 64.dp)
                .background(
                    color = if (isChildPressed) Color(0xFF1565C0) else Color(0xFF42A5F5),
                    shape = RoundedCornerShape(8.dp)
                )
                .pointerInput(Unit) {
                    awaitEachGesture {
                        // Main 阶段：接收按下事件，进入按压态
                        val down = awaitFirstDown(pass = PointerEventPass.Main)
                        isChildPressed = true

                        while (true) {
                            // Main 阶段：检查是否正常抬起
                            val mainEvent = awaitPointerEvent(PointerEventPass.Main)
                            val mainChange = mainEvent.changes.firstOrNull { it.id == down.id } ?: break

                            if (mainChange.changedToUpIgnoreConsumed()) {
                                // 只有在未被父容器消费的情况下，才算有效点击
                                if (!mainChange.isConsumed) {
                                    mainChange.consume()
                                    clickCount++
                                }
                                isChildPressed = false
                                break
                            }

                            // Final 阶段（同一帧事件内）：确认最终消费结果
                            // 无论是父容器在 Initial 拦截，还是其他节点在 Main 消费，这里都能统一兜底
                            val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                            val finalChange = finalEvent.changes.firstOrNull { it.id == down.id } ?: break

                            if (finalChange.isConsumed) {
                                // 已被拦截，立即重置按压 UI 并退出本次手势追踪
                                isChildPressed = false
                                break
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "点击次数: $clickCount",
                color = Color.White
            )
        }
    }
}