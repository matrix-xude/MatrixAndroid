package com.xxd.compose.ui.animate.transition

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 A（单主时钟状态机）：
 *             1. updateTransition 多属性同帧协同 + isTransitioningTo 双向差异化 AnimationSpec
 *             2. SeekableTransitionState + rememberTransition 手动拖拽进度 seekTo / animateTo
 */

private enum class CardVisualState { Collapsed, Expanded }

@Composable
fun UpdateAndSeekableDemo() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        UpdateTransitionSection()
        SeekableTransitionSection()
    }
}

@Composable
private fun UpdateTransitionSection() {
    var cardState by remember { mutableStateOf(CardVisualState.Collapsed) }

    // 管线 A 核心：由唯一 LaunchedEffect 监听 withFrameNanos，广播统一的 playTimeNanos 给所有子动画
    val transition = updateTransition(targetState = cardState, label = "cardMultiProp")

    // 使用 transitionSpec 针对不同切换方向指定不同规格：展开用弹簧，收起用线性缓动
    val width by transition.animateDp(
        transitionSpec = {
            if (CardVisualState.Collapsed isTransitioningTo CardVisualState.Expanded) {
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            } else {
                tween(durationMillis = 300)
            }
        },
        label = "width"
    ) { state ->
        when (state) {
            CardVisualState.Collapsed -> 140.dp
            CardVisualState.Expanded -> 300.dp
        }
    }

    val cornerRadius by transition.animateDp(label = "cornerRadius") { state ->
        when (state) {
            CardVisualState.Collapsed -> 36.dp
            CardVisualState.Expanded -> 12.dp
        }
    }

    val bgColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 500) },
        label = "bgColor"
    ) { state ->
        when (state) {
            CardVisualState.Collapsed -> Color(0xFF26A69A)
            CardVisualState.Expanded -> Color(0xFF5C6BC0)
        }
    }

    val elevationScale by transition.animateFloat(label = "elevationScale") { state ->
        when (state) {
            CardVisualState.Collapsed -> 1f
            CardVisualState.Expanded -> 1.06f
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "1. updateTransition 多属性同帧协同（展开走 Spring，收起走 Tween）",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "currentState=${transition.currentState}, targetState=${transition.targetState}",
                style = MaterialTheme.typography.labelMedium
            )

            Box(
                modifier = Modifier
                    .size(width = width, height = 76.dp)
                    .graphicsLayer {
                        scaleX = elevationScale
                        scaleY = elevationScale
                    }
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bgColor)
                    .clickable {
                        cardState = if (cardState == CardVisualState.Collapsed) {
                            CardVisualState.Expanded
                        } else {
                            CardVisualState.Collapsed
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (cardState == CardVisualState.Expanded) "Expanded (点击收起)" else "Collapsed (点击展开)",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SeekableTransitionSection() {
    val scope = rememberCoroutineScope()
    // 关键 API：SeekableTransitionState 支持通过手势/Slider 精确控制任意进度 fraction (0f..1f)
    val seekableState = remember { SeekableTransitionState(CardVisualState.Collapsed) }
    val transition = rememberTransition(transitionState = seekableState, label = "seekableCard")

    val boxWidth by transition.animateDp(
        transitionSpec = { tween(durationMillis = 600) },
        label = "seekWidth"
    ) { state ->
        if (state == CardVisualState.Expanded) 280.dp else 96.dp
    }

    val boxColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 600) },
        label = "seekColor"
    ) { state ->
        if (state == CardVisualState.Expanded) Color(0xFFFF7043) else Color(0xFF42A5F5)
    }

    val rotation by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 600) },
        label = "seekRotation"
    ) { state ->
        if (state == CardVisualState.Expanded) 180f else 0f
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "2. SeekableTransitionState + rememberTransition（手动 seek 进度）",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "fraction = ${"%.2f".format(seekableState.fraction)} | current=${seekableState.currentState} -> target=${seekableState.targetState}",
                style = MaterialTheme.typography.labelMedium
            )

            // 计算当前进度：统一映射为 0f (Collapsed) 到 1f (Expanded)，
            // fraction 是根据 currentState 到 targetState 之间映射到[0,1]，所以需要观察currentState，targetState本身的修改
            val currentProgress = when {
                seekableState.currentState == CardVisualState.Collapsed && seekableState.targetState == CardVisualState.Collapsed -> 0f
                seekableState.currentState == CardVisualState.Expanded && seekableState.targetState == CardVisualState.Expanded -> 1f
                seekableState.currentState == CardVisualState.Collapsed && seekableState.targetState == CardVisualState.Expanded -> seekableState.fraction
                seekableState.currentState == CardVisualState.Expanded && seekableState.targetState == CardVisualState.Collapsed -> 1f - seekableState.fraction
                else -> 0f
            }

            Slider(
                value = currentProgress,
                onValueChange = { progress ->
                    scope.launch {
                        // 根据 currentState 决定目标状态，使拖动方向与逻辑一致
                        if (seekableState.currentState == CardVisualState.Expanded) {
                            seekableState.seekTo(
                                fraction = 1f - progress,
                                targetState = CardVisualState.Collapsed
                            )
                        } else {
                            seekableState.seekTo(
                                fraction = progress,
                                targetState = CardVisualState.Expanded
                            )
                        }
                    }
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch { seekableState.animateTo(CardVisualState.Expanded) }
                }) {
                    Text("animateTo Expanded")
                }
                OutlinedButton(onClick = {
                    scope.launch { seekableState.animateTo(CardVisualState.Collapsed) }
                }) {
                    Text("animateTo Collapsed")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .size(width = boxWidth, height = 64.dp)
                        .graphicsLayer { rotationZ = rotation }
                        .clip(RoundedCornerShape(14.dp))
                        .background(boxColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Seek", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
