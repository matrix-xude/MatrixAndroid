package com.xxd.compose.ui.animate.beginner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/24
 *    desc   : 入门级动画
 *              1. 单属性平滑过渡：animate*AsState
 *                  适合“状态变了，数值跟着变”的场景，比如点击切换颜色或尺寸。
 *              2. 组件显隐过渡：AnimatedVisibility
 *                  适合控制元素的出现与消失，支持组合多种 EnterTransition 和 ExitTransition。
 *              3. 多属性联动：updateTransition
 *                  当同一个状态需要同时驱动多个属性（如圆角、颜色、缩放）时，用 Transition 统一管理更清晰。
 *              4. 协程精确编排：Animatable + graphicsLayer
 *                  适合需要按顺序执行多段动画（如点击回弹、抖动）的场景。配合 graphicsLayer 读取 .value，动画全程零重组。
 */

@Composable
fun SimpleStateAnimation() {
    var expanded by remember { mutableStateOf(false) }

    val size by animateDpAsState(
        targetValue = if (expanded) 150.dp else 80.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "size"
    )
    val color by animateColorAsState(
        targetValue = if (expanded) Color(0xFF6200EE) else Color(0xFF03DAC5),
        label = "color"
    )

    Box(
        modifier = Modifier
            .size(size)
            .background(color, RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
    )
}

@Composable
fun VisibilityAnimation() {
    var visible by remember { mutableStateOf(true) }

    Column {
        Button(onClick = { visible = !visible }) {
            Text(if (visible) "隐藏" else "显示")
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(120.dp)
                    .background(Color.Cyan, RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
fun MultiPropertyAnimation() {
    var isSelected by remember { mutableStateOf(false) }
    val transition = updateTransition(targetState = isSelected, label = "cardTransition")

    val cornerRadius by transition.animateDp(label = "corner") { selected ->
        if (selected) 32.dp else 8.dp
    }
    val bgColor by transition.animateColor(label = "color") { selected ->
        if (selected) Color(0xFFFFB74D) else Color(0xFFE0E0E0)
    }

    Box(
        modifier = Modifier
            .size(100.dp)
            .background(bgColor, RoundedCornerShape(cornerRadius))
            .clickable { isSelected = !isSelected }
    )
}

@Composable
fun BounceClickAnimation() {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .size(100.dp)
            // 在 Draw 阶段读取，跳过 Composition 和 Layout
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(Color(0xFF4CAF50), CircleShape)
            .clickable {
                scope.launch {
                    // 串行编排：先快速缩小，再弹簧回弹
                    scale.animateTo(0.8f, animationSpec = tween(100))
                    scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.4f))
                }
            }
    )
}