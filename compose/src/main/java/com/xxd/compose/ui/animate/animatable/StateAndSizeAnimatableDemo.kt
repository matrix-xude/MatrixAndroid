package com.xxd.compose.ui.animate.animatable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 B（Animatable + MutatorMutex）：
 *             1. animate*AsState（SideEffect -> Channel.CONFLATED -> LaunchedEffect -> Animatable.animateTo）
 *             2. Modifier.animateContentSize（LayoutModifierNode 内部持有 Animatable<IntSize>）
 */

@Composable
fun AnimateAsStateDemo() {
    var active by remember { mutableStateOf(false) }
    var finishCount by remember { mutableIntStateOf(0) }
    var lastFinishedMsg by remember { mutableStateOf("尚未完成") }

    // 1. animateDpAsState：尺寸变化（带 finishedListener 回调）
    val boxSize by animateDpAsState(
        targetValue = if (active) 128.dp else 72.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        finishedListener = { finalDp ->
            finishCount++
            lastFinishedMsg = "第 $finishCount 次结束，最终尺寸 = $finalDp"
        },
        label = "boxSize"
    )

    // 2. animateColorAsState：颜色过渡（Oklab/sRGB 矢量插值）
    val boxColor by animateColorAsState(
        targetValue = if (active) Color(0xFF7C4DFF) else Color(0xFF00BFA5),
        animationSpec = tween(durationMillis = 600),
        label = "boxColor"
    )

    // 3. animateFloatAsState：旋转角度（配合 graphicsLayer 在 Draw 阶段读取，避免重组）
    val rotation by animateFloatAsState(
        targetValue = if (active) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "rotation"
    )

    // 4. animateIntOffsetAsState：整数像素位移（适合直接喂给 Modifier.offset { ... }）
    val offset by animateIntOffsetAsState(
        targetValue = if (active) IntOffset(280, 0) else IntOffset(0, 0),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "offset"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "animate*AsState 属于 Fire-and-forget 模式：内部通过 Channel(CONFLATED) + Animatable 驱动。高频连点按钮可观察打断时的速度连续性，以及 finishedListener 仅在真正到达目标时回调。",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { active = !active }) {
                Text(if (active) "切回初始态" else "切换到激活态")
            }
        }

        Text(text = "finishedListener 状态：$lastFinishedMsg", style = MaterialTheme.typography.labelLarge)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset { offset }
                    .size(boxSize)
                    .graphicsLayer { rotationZ = rotation }
                    .background(boxColor, RoundedCornerShape(18.dp))
                    .clickable { active = !active },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (active) "ON" else "OFF",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AnimateContentSizeDemo() {
    var expanded by remember { mutableStateOf(false) }
    var cardMode by remember { mutableIntStateOf(0) }
    var sizeLog by remember { mutableStateOf("等待尺寸变化...") }

    val shortText = "Modifier.animateContentSize 内部不走 Transition，而是由 LayoutModifierNode 直接持有 Animatable<IntSize>。"
    val longText = shortText +
        "\n\n当子节点在 measure() 阶段返回的新宽高与上一次不同时，节点会启动协程执行 animatable.animateTo(targetSize)，" +
        "通过管线 B（SuspendAnimation.kt）平滑过渡容器边界，并自动触发 finishedListener(initialValue, targetValue)。"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "1. 点击卡片展开/收起文本，观察 Modifier.animateContentSize 的平滑宽高过渡与 finishedListener 回调",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(text = "尺寸回调日志：$sizeLog", style = MaterialTheme.typography.labelMedium)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // 关键 API：放在需要平滑改变尺寸的容器上，通常置于 padding 之前或之后视裁剪需求而定
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        finishedListener = { initialSize, targetSize ->
                            sizeLog = "${initialSize.width}x${initialSize.height} -> ${targetSize.width}x${targetSize.height}"
                        }
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (expanded) "点击收起 ▲" else "点击展开 ▼",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (expanded) longText else shortText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text(
            text = "2. 动态切换不同高度的子布局（宽高同时变化）",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("紧凑", "中等", "大块").forEachIndexed { idx, label ->
                OutlinedButton(onClick = { cardMode = idx }) {
                    Text(label)
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E88E5))
                .animateContentSize(animationSpec = tween(durationMillis = 350))
                .padding(16.dp)
        ) {
            when (cardMode) {
                0 -> Text("紧凑状态", color = Color.White)
                1 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("中等状态标题", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("这里多了一行副标题，触发容器宽高同时平滑变化。", color = Color.White.copy(alpha = 0.9f))
                }
                else -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("大块展开状态", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("占据整行宽度并包含更多内容区域。", color = Color.White.copy(alpha = 0.9f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("额外内容区域", color = Color.White)
                    }
                }
            }
        }
    }
}
