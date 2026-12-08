package com.xxd.compose.ui.animate.spec

import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.xxd.compose.theme.CustomTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L0 数学与规格层 Demo：
 *             1. Spring (二阶常微分方程) vs Tween (三次贝塞尔曲线 + Lerp)
 *             2. Keyframes / Repeatable / Snap 组合规格
 *             3. 自定义 TwoWayConverter<T, AnimationVector2D>
 */

@Composable
fun SpringVsTweenDemo() {
    var atEnd by remember { mutableStateOf(false) }
    var dampingRatio by remember { mutableFloatStateOf(Spring.DampingRatioMediumBouncy) }
    var stiffness by remember { mutableFloatStateOf(Spring.StiffnessLow) }

    val targetOffset = if (atEnd) 220.dp else 0.dp

    // 1. 物理弹簧模型（二阶 ODE）：无固定时长，快速反向打断时天然继承当前速度
    val springOffset by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = spring(
            dampingRatio = dampingRatio,
            stiffness = stiffness
        ),
        label = "springOffset"
    )

    // 2. 补间模型（三次贝塞尔 + Lerp）：固定时长 800ms，快速打断时速度不会物理惯性延续
    val tweenFastOutSlowIn by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "tweenFastOutSlowIn"
    )

    // 3. 自定义三次贝塞尔曲线（带轻微过冲效果）
    val tweenCustomBezier by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = tween(
            durationMillis = 800,
            easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
        ),
        label = "tweenCustomBezier"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "快速连点「切换目标」按钮，对比 Spring 打断时的速度连续性与 Tween 的曲线差异",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(onClick = { atEnd = !atEnd }) {
            Text(if (atEnd) "返回起点 (0.dp)" else "移动到终点 (220.dp)")
        }

        // 调节 Spring 的阻尼比与刚度
        Text("Spring dampingRatio: ${"%.2f".format(dampingRatio)}")
        Slider(
            value = dampingRatio,
            onValueChange = { dampingRatio = it },
            valueRange = 0.2f..1.2f
        )

        Text("Spring stiffness: ${stiffness.toInt()}")
        Slider(
            value = stiffness,
            onValueChange = { stiffness = it },
            valueRange = 50f..1500f
        )

        SpecTrackRow(title = "spring(动态阻尼/刚度)", offsetDp = springOffset, color = Color(0xFF4CAF50))
        SpecTrackRow(title = "tween(800ms, FastOutSlowIn)", offsetDp = tweenFastOutSlowIn, color = Color(0xFF2196F3))
        SpecTrackRow(title = "tween(800ms, Overshoot Bezier)", offsetDp = tweenCustomBezier, color = Color(0xFFFF9800))
    }
}

@Composable
private fun SpecTrackRow(
    title: String,
    offsetDp: androidx.compose.ui.unit.Dp,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = offsetDp)
                    .size(36.dp)
                    .background(color, CircleShape)
            )
        }
    }
}

@Composable
fun KeyframesAndSnapDemo() {
    var mode by remember { mutableIntStateOf(0) }
    var triggered by remember { mutableStateOf(false) }

    val target = if (triggered) 220.dp else 0.dp

    // 1. Keyframes：在不同时间节点精确控制数值与局部 Easing 曲线
    val keyframesOffset by animateDpAsState(
        targetValue = target,
        animationSpec = keyframes {
            durationMillis = 1200
            if (triggered) {
                0.dp at 0 using LinearEasing
                60.dp at 250 using FastOutSlowInEasing
                180.dp at 700 using LinearEasing
                240.dp at 950 // 超过目标再回落
                220.dp at 1200
            } else {
                220.dp at 0
                0.dp at 500 using FastOutSlowInEasing
            }
        },
        label = "keyframesOffset"
    )

    // 2. Repeatable：将 DurationBasedAnimationSpec 包装为有限次数循环
    val repeatableOffset by animateDpAsState(
        targetValue = target,
        animationSpec = repeatable(
            iterations = 3,
            animation = tween(durationMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "repeatableOffset"
    )

    // 3. Snap：无中间插值，等待 delayMillis 后瞬时跳变到目标值
    val snapOffset by animateDpAsState(
        targetValue = target,
        animationSpec = snap(delayMillis = 300),
        label = "snapOffset"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Keyframes（多段关键帧）、Repeatable（有限次往返）、Snap（延时瞬移）同屏对比",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                mode++
                triggered = !triggered
            }) {
                Text(if (triggered) "回到起点" else "触发动画 (第 $mode 次)")
            }
        }

        SpecTrackRow(
            title = "keyframes (1200ms 多段关键帧 + 过冲)",
            offsetDp = keyframesOffset,
            color = Color(0xFF9C27B0)
        )
        SpecTrackRow(title = "repeatable (3次 Reverse 往返)", offsetDp = repeatableOffset, color = Color(0xFFE91E63))
        SpecTrackRow(title = "snap (delay 300ms 瞬时跳变)", offsetDp = snapOffset, color = Color(0xFF607D8B))
    }
}

/**
 * 自定义极坐标数据类：演示如何通过 TwoWayConverter 接入 Compose 动画矢量引擎
 */
private data class PolarPoint(
    val radius: Float,
    val angleDegrees: Float
)

/**
 * 将 PolarPoint 与底层无状态 AnimationVector2D 双向互转：
 * v1 -> radius，v2 -> angleDegrees
 */
private val PolarPointConverter = TwoWayConverter<PolarPoint, AnimationVector2D>(
    convertToVector = { point -> AnimationVector2D(point.radius, point.angleDegrees) },
    convertFromVector = { vector -> PolarPoint(radius = vector.v1, angleDegrees = vector.v2) }
)

@Composable
fun CustomConverterDemo() {
    val presets = remember {
        listOf(
            PolarPoint(radius = 30f, angleDegrees = 0f),
            PolarPoint(radius = 110f, angleDegrees = 120f),
            PolarPoint(radius = 80f, angleDegrees = 260f),
            PolarPoint(radius = 120f, angleDegrees = 420f)
        )
    }
    var index by remember { mutableIntStateOf(0) }
    val targetPoint = presets[index]

    // 直接使用泛型入口 animateValueAsState + 自定义 TwoWayConverter
    // 注意：由于在极坐标系做插值，小球会沿着螺旋/弧线轨迹运动，而非笛卡尔直线
    val animatedPolar by animateValueAsState(
        targetValue = targetPoint,
        typeConverter = PolarPointConverter,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "polarPoint"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "自定义 TwoWayConverter<PolarPoint, AnimationVector2D>：对极坐标 (radius, angle) 插值形成弧线/螺旋轨迹",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEachIndexed { i, _ ->
                OutlinedButton(onClick = { index = i }) {
                    Text("点 ${i + 1}")
                }
            }
        }

        Text(
            text = "当前矢量解码值：radius = ${"%.1f".format(animatedPolar.radius)}, angle = ${
                "%.1f".format(
                    animatedPolar.angleDegrees
                )
            }°",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .size(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            // 参考同心圆
            listOf(40f, 80f, 120f).forEach { r ->
                drawCircle(
                    color = Color.Gray.copy(alpha = 0.3f),
                    radius = r.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            val rad = animatedPolar.angleDegrees * PI / 180.0
            val rPx = animatedPolar.radius.dp.toPx()
            val dotCenter = Offset(
                x = center.x + (rPx * cos(rad)).toFloat(),
                y = center.y + (rPx * sin(rad)).toFloat()
            )

            drawLine(
                color = Color(0xFF3F51B5).copy(alpha = 0.5f),
                start = center,
                end = dotCenter,
                strokeWidth = 2.dp.toPx()
            )
            drawCircle(
                color = Color(0xFF3F51B5),
                radius = 12.dp.toPx(),
                center = dotCenter
            )
        }
    }
}
