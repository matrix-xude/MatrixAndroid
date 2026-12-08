package com.xxd.compose.ui.animate.animatable

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 B（指令式精确控制）：
 *             1. Animatable 协程串行 / 并行编排 + updateBounds 边界限制
 *             2. pointerInput + VelocityTracker + Animatable.snapTo / animateDecay / animateTo 手势惯性回弹
 */

@Composable
fun CoroutineChoreographyDemo() {
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    // Color 专用 Animatable（来自 androidx.compose.animation.Animatable）
    val color = remember { Animatable(Color(0xFF42A5F5)) }

    var phaseLog by remember { mutableStateOf("点击下方按钮体验协程串行 / 并行编排") }

    // 关键 API：updateBounds 为 Animatable 设置硬性数值上下界，超出边界时动画自动提前终止
    LaunchedEffect(Unit) {
        offsetX.updateBounds(lowerBound = 0f, upperBound = 460f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Animatable = AnimationState + MutatorMutex + 边界限制。借助协程挂起特性，可轻松编排严格串行或并发多属性动画。",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(text = "当前阶段：$phaseLog", style = MaterialTheme.typography.labelLarge)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        rotationZ = rotation.value
                    }
                    .background(color.value, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Box", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                scope.launch {
                    // 串行编排：前一个 suspend 函数返回后才执行下一个
                    phaseLog = "串行 1/3：蓄力缩小"
                    scale.animateTo(0.75f, tween(180))

                    phaseLog = "串行 2/3：尝试冲刺到 800f（被 updateBounds=460f 截断）"
                    val result = offsetX.animateTo(
                        targetValue = 800f,
                        animationSpec = tween(500)
                    )

                    phaseLog = "串行 3/3：回弹放大（上一步结束原因：${result.endReason}）"
                    scale.animateTo(1.15f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    scale.animateTo(1f, spring())
                }
            }) {
                Text("串行 + Bounds")
            }

            Button(onClick = {
                scope.launch {
                    phaseLog = "并行编排：async 同时驱动位移 + 旋转 + 变色"
                    // 并行编排：多个独立 Animatable 在同一协程作用域并发执行
                    val targetX = if (offsetX.value > 200f) 0f else 420f
                    val targetColor = if (targetX > 0f) Color(0xFFEC407A) else Color(0xFF42A5F5)
                    val jobs = listOf(
                        async { offsetX.animateTo(targetX, spring(stiffness = Spring.StiffnessLow)) },
                        async { rotation.animateTo(rotation.value + 360f, tween(700)) },
                        async { color.animateTo(targetColor, tween(700)) }
                    )
                    jobs.awaitAll()
                    phaseLog = "并行编排全部完成"
                }
            }) {
                Text("并行编排")
            }

            OutlinedButton(onClick = {
                scope.launch {
                    // snapTo：无过渡立即复位（同样受 MutatorMutex 保护，会自动打断运行中的动画）
                    offsetX.snapTo(0f)
                    scale.snapTo(1f)
                    rotation.snapTo(0f)
                    color.snapTo(Color(0xFF42A5F5))
                    phaseLog = "已通过 snapTo 瞬间复位"
                }
            }) {
                Text("snapTo 复位")
            }
        }
    }
}

@Composable
fun GestureFlingDemo() {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val ballSizeDp = 64.dp
    val ballSizePx = with(density) { ballSizeDp.toPx() }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var gestureLog by remember { mutableStateOf("拖动小球并快速甩出，体验 snapTo + animateDecay + 撞边回弹") }

    // 使用 Animatable<Offset, AnimationVector2D> 同时管理 X / Y 二维位移
    val position = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "pointerInput + VelocityTracker + Animatable：拖动中 snapTo 跟手，松手后按初速度 animateDecay 惯性滑行，触发边界后 animateTo 弹簧回弹。",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(text = gestureLog, style = MaterialTheme.typography.labelLarge)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .onSizeChanged { size ->
                    containerSize = size
                    val maxX = (size.width - ballSizePx).coerceAtLeast(0f)
                    val maxY = (size.height - ballSizePx).coerceAtLeast(0f)
                    // 给二维 Animatable 设置容器活动范围边界
                    position.updateBounds(
                        lowerBound = Offset(0f, 0f),
                        upperBound = Offset(maxX, maxY)
                    )
                    if (position.value == Offset.Zero && maxX > 0f) {
                        scope.launch {
                            position.snapTo(Offset(maxX / 2f, maxY / 2f))
                        }
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            position.value.x.roundToInt(),
                            position.value.y.roundToInt()
                        )
                    }
                    .size(ballSizeDp)
                    .background(Color(0xFF673AB7), CircleShape)
                    .pointerInput(containerSize) {
                        val velocityTracker = VelocityTracker()
                        detectDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                                gestureLog = "拖动中（snapTo 实时跟手）"
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                // 记录手指轨迹采样点用于计算松手瞬时速度
                                velocityTracker.addPosition(
                                    change.uptimeMillis,
                                    change.position + position.value
                                )
                                scope.launch {
                                    position.snapTo(position.value + dragAmount)
                                }
                            },
                            onDragEnd = {
                                val velocity = velocityTracker.calculateVelocity()
                                val initialVelocity = Offset(velocity.x, velocity.y)
                                gestureLog = "松手甩出：vx=${velocity.x.toInt()}, vy=${velocity.y.toInt()} -> animateDecay"

                                scope.launch {
                                    // 1. 先按初速度执行指数衰减滑行（DecayAnimation）
                                    val decayResult = position.animateDecay(
                                        initialVelocity = initialVelocity,
                                        animationSpec = exponentialDecay(frictionMultiplier = 1.5f)
                                    )
                                    // 2. 如果撞到边界（BoundReached），向容器中心轻微回弹一段演示 TargetBasedAnimation 衔接
                                    if (decayResult.endReason == androidx.compose.animation.core.AnimationEndReason.BoundReached) {
                                        val maxX = (containerSize.width - ballSizePx).coerceAtLeast(0f)
                                        val maxY = (containerSize.height - ballSizePx).coerceAtLeast(0f)
                                        val safeTarget = Offset(
                                            x = position.value.x.coerceIn(24f, (maxX - 24f).coerceAtLeast(24f)),
                                            y = position.value.y.coerceIn(24f, (maxY - 24f).coerceAtLeast(24f))
                                        )
                                        gestureLog = "触发边界（BoundReached）-> 弹簧回弹"
                                        position.animateTo(
                                            targetValue = safeTarget,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    } else {
                                        gestureLog = "惯性自然衰减停止"
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("拖我", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
