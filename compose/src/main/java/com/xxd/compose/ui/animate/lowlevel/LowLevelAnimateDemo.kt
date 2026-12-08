package com.xxd.compose.ui.animate.lowlevel

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimation
import androidx.compose.animation.core.FloatExponentialDecaySpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L1~L2 底层帧循环通道 Demo：
 *             1. 跳过 Animatable，直接手动构造 AnimationState 调用 animateDecay / animateTo，
 *                以及使用顶层挂起函数 animate() / animateDecay()（类似 DefaultFlingBehavior 极致低开销路径）
 *             2. 直接构造无状态 TargetBasedAnimation / DecayAnimation + withFrameNanos 手动推进帧时钟
 */

@Composable
fun AnimationStateFlingDemo() {
    val scope = rememberCoroutineScope()
    var activeJob by remember { mutableStateOf<Job?>(null) }

    // 模拟 DefaultFlingBehavior：不经过 Animatable（无 MutatorMutex 包装），直接持有/创建 AnimationState
    var flingOffsetPx by remember { mutableFloatStateOf(0f) }
    var flingVelocity by remember { mutableFloatStateOf(0f) }
    var statusText by remember { mutableStateOf("待触发") }

    // 顶层裸挂起函数 animate() 演示状态
    var topLevelOffsetPx by remember { mutableFloatStateOf(0f) }
    var topLevelVelocity by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "1. 手动 AnimationState + animateDecay / animateTo（跳过 Animatable，直接走 SuspendAnimation.kt）",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("状态：$statusText")
                Text("value = ${"%.1f".format(flingOffsetPx)} px, velocity = ${"%.1f".format(flingVelocity)} px/s")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(flingOffsetPx.roundToInt(), 0) }
                            .size(40.dp)
                            .background(Color(0xFF009688), CircleShape)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        activeJob?.cancel()
                        activeJob = scope.launch {
                            statusText = "AnimationState.animateDecay 滑行中..."
                            // 每次按需构造 AnimationState(初始位置, 初速度)，走 DecayAnimation
                            val state = AnimationState(
                                initialValue = 0f,
                                initialVelocity = 1800f
                            )
                            var lastValue = 0f
                            state.animateDecay(exponentialDecay(frictionMultiplier = 1.6f)) {
                                // 每帧通过 AnimationScope 回调增量/当前值与速度
                                val delta = value - lastValue
                                lastValue = value
                                flingOffsetPx = (flingOffsetPx + delta).coerceIn(0f, 620f)
                                flingVelocity = velocity
                                // 撞到右边界提前终止帧循环
                                if (flingOffsetPx >= 620f) {
                                    cancelAnimation()
                                }
                            }
                            statusText = "Decay 结束 (已停止或撞边)"
                            flingVelocity = 0f
                        }
                    }) {
                        Text("Decay 惯性滑行")
                    }

                    OutlinedButton(onClick = {
                        activeJob?.cancel()
                        activeJob = scope.launch {
                            statusText = "AnimationState.animateTo 弹簧复位..."
                            val state = AnimationState(initialValue = flingOffsetPx)
                            state.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            ) {
                                flingOffsetPx = value
                                flingVelocity = velocity
                            }
                            statusText = "复位完成"
                            flingVelocity = 0f
                        }
                    }) {
                        Text("animateTo 复位")
                    }
                }
            }
        }

        Text(
            text = "2. 顶层裸挂起函数 animate() / animateDecay()（最简一次性帧循环）",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("value = ${"%.1f".format(topLevelOffsetPx)} px, velocity = ${"%.1f".format(topLevelVelocity)} px/s")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(topLevelOffsetPx.roundToInt(), 0) }
                            .size(40.dp)
                            .background(Color(0xFFFF5722), CircleShape)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        scope.launch {
                            val target = if (topLevelOffsetPx < 300f) 560f else 0f
                            // 顶层挂起函数 animate()：内部临时建 AnimationState + TargetBasedAnimation
                            animate(
                                initialValue = topLevelOffsetPx,
                                targetValue = target,
                                animationSpec = tween(durationMillis = 700)
                            ) { value, velocity ->
                                topLevelOffsetPx = value
                                topLevelVelocity = velocity
                            }
                        }
                    }) {
                        Text("顶层 animate()")
                    }

                    OutlinedButton(onClick = {
                        scope.launch {
                            topLevelOffsetPx = 0f
                            // 顶层挂起函数 animateDecay()：内部临时建 DecayAnimation
                            animateDecay(
                                initialValue = 0f,
                                initialVelocity = 1500f,
                                animationSpec = FloatExponentialDecaySpec(frictionMultiplier = 2.0f)
                            ) { value, velocity ->
                                topLevelOffsetPx = value.coerceIn(0f, 580f)
                                topLevelVelocity = velocity
                            }
                        }
                    }) {
                        Text("顶层 animateDecay()")
                    }
                }
            }
        }
    }
}

@Composable
fun DirectAnimationFrameDemo() {
    val scope = rememberCoroutineScope()
    var loopJob by remember { mutableStateOf<Job?>(null) }

    var animType by remember { mutableStateOf("未启动") }
    var currentVal by remember { mutableFloatStateOf(0f) }
    var currentVel by remember { mutableFloatStateOf(0f) }
    var playTimeMs by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "直接构造无状态门面类 TargetBasedAnimation / DecayAnimation，并在 while + withFrameNanos 中手动查询 getValueFromNanos / getVelocityFromNanos / isFinishedFromNanos",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("当前驱动：$animType", fontWeight = FontWeight.SemiBold)
                Text("playTime = ${"%.1f".format(playTimeMs)} ms")
                Text("value = ${"%.2f".format(currentVal)} px")
                Text("velocity = ${"%.2f".format(currentVel)} px/s")
                Text("isFinishedFromNanos = $finished")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(currentVal.coerceIn(0f, 600f).roundToInt(), 0) }
                    .size(40.dp)
                    .background(Color(0xFF3F51B5), CircleShape)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                loopJob?.cancel()
                loopJob = scope.launch {
                    animType = "TargetBasedAnimation (Spring)"
                    val target = if (currentVal < 300f) 560f else 0f
                    // L1 无状态动画对象：纯数学计算，不绑定任何生命周期或帧时钟
                    val anim = TargetBasedAnimation(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        typeConverter = Float.VectorConverter,
                        initialValue = currentVal,
                        targetValue = target,
                        initialVelocity = currentVel
                    )
                    // L2 手动接入 MonotonicFrameClock（withFrameNanos）
                    val startTime = withFrameNanos { it }
                    finished = false
                    while (!finished) {
                        val playTimeNanos = withFrameNanos { it } - startTime
                        playTimeMs = playTimeNanos / 1_000_000f
                        currentVal = anim.getValueFromNanos(playTimeNanos)
                        currentVel = anim.getVelocityVectorFromNanos(playTimeNanos).value
                        finished = anim.isFinishedFromNanos(playTimeNanos)
                    }
                    currentVel = 0f
                }
            }) {
                Text("驱动 TargetBased")
            }

            OutlinedButton(onClick = {
                loopJob?.cancel()
                loopJob = scope.launch {
                    animType = "DecayAnimation (一阶 ODE 指数衰减)"
                    // L1 无状态衰减动画对象：给定初速度，无固定目标值
                    val decay = DecayAnimation(
                        animationSpec = FloatExponentialDecaySpec(frictionMultiplier = 1.8f),
                        initialValue = 0f,
                        initialVelocity = 1600f
                    )
                    val startTime = withFrameNanos { it }
                    finished = false
                    while (!finished) {
                        val playTimeNanos = withFrameNanos { it } - startTime
                        playTimeMs = playTimeNanos / 1_000_000f
                        currentVal = decay.getValueFromNanos(playTimeNanos)
                        currentVel = decay.getVelocityVectorFromNanos(playTimeNanos).value
                        finished = decay.isFinishedFromNanos(playTimeNanos)
                    }
                    currentVel = 0f
                }
            }) {
                Text("驱动 DecayAnimation")
            }
        }
    }
}
