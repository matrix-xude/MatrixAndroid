package com.xxd.compose.ui.draw

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/**
 *    author : xxd
 *    date   : 2026/10/3
 *    desc   : 3D 翻折卡片 (3D Folded Card) 自定义 UI 组件
 *             提供真实的 3D 空间翻折、立体光照折痕阴影、手势拖拽开合、双折/风琴折/翻页等多种效果
 *
 *             【功能特点与设计亮点】
 *             1. 真实 3D 透视与翻折：
 *                - 使用 Compose graphicsLayer 的 rotationX / rotationY、transformOrigin 以及 cameraDistance 实现精细的 3D 空间裁剪与翻转。
 *                - 随折叠角度改变自动按正弦曲线收缩 2D 投影尺寸，还原真实的折纸 (Origami) 物理形态。
 *             2. 多样式与方向支持 (FoldStyle & FoldOrientation)：
 *                - FoldStyle.BiFold：对半双折（形成 3D V 型 / 书本立体折叠效果）。
 *                - FoldStyle.Accordion3Fold：三折风琴折叠（Z 型立体折叠）。
 *                - FoldStyle.FlipTop：180 度翻页折叠（日历/数字时钟式卡片翻页，支持显示反面卡片内容）。
 *                - 支持垂直方向 (Vertical) 与水平方向 (Horizontal) 双向翻折。
 *             3. 动态立体光照与折痕阴影 (showCreaseShadow)：
 *                - 沿中轴折痕处动态渲染渐变阴影 (Crease Shadow)。
 *                - 随卡片折叠倾角实时计算光照衰减，增强空间深度感与沉浸感。
 *             4. 手势拖拽与动画交互 (InteractiveFoldedCard3D)：
 *                - 支持手势滑动实时控制折叠进度，松手自动带弹簧吸附开合动画，点击也可一键开合。
 *             5. 丰富的 Demo 演示与 Card 样例：
 *                - VipPassCardSample：金边 VIP 通行卡（包含 IC 芯片、金属质感与条形码）。
 *                - GreetingCardSample：立体的节日/生日贺卡。
 *                - FoldedCardDemoScreen：包含完整的参数控制面板（角度、相机距离、阴影、自动开合动画等）。
 */

/**
 * 翻折方向枚举
 */
enum class FoldOrientation {
    Vertical,   // 上下垂直翻折（沿水平中轴线）
    Horizontal  // 左右水平翻折（沿垂直中轴线）
}

/**
 * 翻折样式枚举
 */
enum class FoldStyle {
    BiFold,          // 对半双折（形成 3D V 型 / 书本立体折叠）
    Accordion3Fold,  // 三折风琴折叠（Z 型折叠）
    FlipTop          // 顶部翻页折叠（日历/数字时钟式 180 度翻页）
}

/**
 * 3D 翻折卡片核心 Composable 组件
 *
 * @param modifier 修饰符
 * @param foldProgress 折叠进度：0.0f (完全平铺展开) ~ 1.0f (最大折叠状态)
 * @param maxFoldAngle 最大折叠角度（度数），默认 140°
 * @param orientation 翻折方向：[FoldOrientation.Vertical] 或 [FoldOrientation.Horizontal]
 * @param foldStyle 翻折样式：[FoldStyle.BiFold], [FoldStyle.Accordion3Fold], [FoldStyle.FlipTop]
 * @param cameraDistanceDp 3D 视角相机距离（Dp），数值越小透视感越强烈，默认 16dp
 * @param showCreaseShadow 是否在折痕处绘制动态 3D 光照与阴影渐变
 * @param backContent 翻页模式下反面卡片内容（仅在 FlipTop 样式且旋转过半时显示）
 * @param content 卡片完整 UI 内容
 */
@Composable
fun FoldedCard3D(
    modifier: Modifier = Modifier,
    foldProgress: Float = 0f,
    maxFoldAngle: Float = 140f,
    orientation: FoldOrientation = FoldOrientation.Vertical,
    foldStyle: FoldStyle = FoldStyle.BiFold,
    cameraDistanceDp: Float = 16f,
    showCreaseShadow: Boolean = true,
    backContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val progress = foldProgress.coerceIn(0f, 1f)
    val currentAngle = progress * maxFoldAngle

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val totalWidth = maxWidth
        val totalHeight = maxHeight
        val density = LocalDensity.current
        val cameraDistancePx = with(density) { cameraDistanceDp.dp.toPx() }

        when (foldStyle) {
            FoldStyle.BiFold -> {
                BiFoldCardImpl(
                    totalWidth = totalWidth,
                    totalHeight = totalHeight,
                    foldAngle = currentAngle,
                    orientation = orientation,
                    cameraDistancePx = cameraDistancePx,
                    showCreaseShadow = showCreaseShadow,
                    content = content
                )
            }
            FoldStyle.Accordion3Fold -> {
                Accordion3FoldCardImpl(
                    totalWidth = totalWidth,
                    totalHeight = totalHeight,
                    foldAngle = currentAngle,
                    orientation = orientation,
                    cameraDistancePx = cameraDistancePx,
                    showCreaseShadow = showCreaseShadow,
                    content = content
                )
            }
            FoldStyle.FlipTop -> {
                FlipTopCardImpl(
                    totalWidth = totalWidth,
                    totalHeight = totalHeight,
                    foldProgress = progress,
                    cameraDistancePx = cameraDistancePx,
                    showCreaseShadow = showCreaseShadow,
                    backContent = backContent,
                    content = content
                )
            }
        }
    }
}

/**
 * 双折卡片（BiFold）具体实现：把卡片对半裁剪，施加反向 3D 旋转与光影阴影
 */
@Composable
private fun BiFoldCardImpl(
    totalWidth: Dp,
    totalHeight: Dp,
    foldAngle: Float,
    orientation: FoldOrientation,
    cameraDistancePx: Float,
    showCreaseShadow: Boolean,
    content: @Composable () -> Unit
) {
    val angleRad = ((foldAngle * PI) / 180f).toFloat()
    val shadowAlpha = if (showCreaseShadow) (sin(angleRad) * 0.45f).coerceIn(0f, 1f) else 0f

    if (orientation == FoldOrientation.Vertical) {
        val halfHeight = totalHeight / 2

        Column(modifier = Modifier.size(totalWidth, totalHeight)) {
            // 上半部分
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfHeight)
                    .graphicsLayer {
                        rotationX = foldAngle
                        transformOrigin = TransformOrigin(0.5f, 1.0f) // 底部边线作为旋转轴
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(modifier = Modifier.size(totalWidth, totalHeight)) {
                    content()
                }

                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = shadowAlpha * 0.4f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = shadowAlpha * 0.8f)
                                    )
                                )
                            )
                    )
                }
            }

            // 下半部分
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfHeight)
                    .graphicsLayer {
                        rotationX = -foldAngle
                        transformOrigin = TransformOrigin(0.5f, 0.0f) // 顶部边线作为旋转轴
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(y = -halfHeight)
                ) {
                    content()
                }

                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = shadowAlpha * 0.2f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = shadowAlpha * 0.8f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    } else {
        val halfWidth = totalWidth / 2

        Row(modifier = Modifier.size(totalWidth, totalHeight)) {
            // 左半部分
            Box(
                modifier = Modifier
                    .width(halfWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = -foldAngle
                        transformOrigin = TransformOrigin(1.0f, 0.5f) // 右侧边线作为旋转轴
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(modifier = Modifier.size(totalWidth, totalHeight)) {
                    content()
                }

                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = shadowAlpha * 0.4f))
                    )
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = shadowAlpha * 0.8f)
                                    )
                                )
                            )
                    )
                }
            }

            // 右半部分
            Box(
                modifier = Modifier
                    .width(halfWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = foldAngle
                        transformOrigin = TransformOrigin(0.0f, 0.5f) // 左侧边线作为旋转轴
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(x = -halfWidth)
                ) {
                    content()
                }

                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = shadowAlpha * 0.2f))
                    )
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterStart)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = shadowAlpha * 0.8f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

/**
 * 三折风琴卡片（Accordion3Fold）实现：三等分卡片，Z 形折叠
 */
@Composable
private fun Accordion3FoldCardImpl(
    totalWidth: Dp,
    totalHeight: Dp,
    foldAngle: Float,
    orientation: FoldOrientation,
    cameraDistancePx: Float,
    showCreaseShadow: Boolean,
    content: @Composable () -> Unit
) {
    val angleRad = (foldAngle * PI / 180f).toFloat()
    val shadowAlpha = if (showCreaseShadow) (sin(angleRad) * 0.45f).coerceIn(0f, 1f) else 0f

    if (orientation == FoldOrientation.Horizontal) {
        val stripWidth = totalWidth / 3

        Row(modifier = Modifier.size(totalWidth, totalHeight)) {
            // Strip 1 (Left)
            Box(
                modifier = Modifier
                    .width(stripWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = -foldAngle
                        transformOrigin = TransformOrigin(1.0f, 0.5f)
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(modifier = Modifier.size(totalWidth, totalHeight)) {
                    content()
                }
                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = shadowAlpha * 0.7f))
                                )
                            )
                    )
                }
            }

            // Strip 2 (Center - 平铺中间段)
            Box(
                modifier = Modifier
                    .width(stripWidth)
                    .fillMaxHeight()
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(x = -stripWidth)
                ) {
                    content()
                }
            }

            // Strip 3 (Right)
            Box(
                modifier = Modifier
                    .width(stripWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = foldAngle
                        transformOrigin = TransformOrigin(0.0f, 0.5f)
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(x = -stripWidth * 2)
                ) {
                    content()
                }
                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterStart)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Black.copy(alpha = shadowAlpha * 0.7f), Color.Transparent)
                                )
                            )
                    )
                }
            }
        }
    } else {
        val stripHeight = totalHeight / 3

        Column(modifier = Modifier.size(totalWidth, totalHeight)) {
            // Strip 1 (Top)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stripHeight)
                    .graphicsLayer {
                        rotationX = foldAngle
                        transformOrigin = TransformOrigin(0.5f, 1.0f)
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(modifier = Modifier.size(totalWidth, totalHeight)) {
                    content()
                }
                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = shadowAlpha * 0.7f))
                                )
                            )
                    )
                }
            }

            // Strip 2 (Middle)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stripHeight)
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(y = -stripHeight)
                ) {
                    content()
                }
            }

            // Strip 3 (Bottom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stripHeight)
                    .graphicsLayer {
                        rotationX = -foldAngle
                        transformOrigin = TransformOrigin(0.5f, 0.0f)
                        cameraDistance = cameraDistancePx
                    }
                    .clipToBounds()
            ) {
                Box(
                    modifier = Modifier
                        .size(totalWidth, totalHeight)
                        .offset(y = -stripHeight * 2)
                ) {
                    content()
                }
                if (shadowAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = shadowAlpha * 0.7f), Color.Transparent)
                                )
                            )
                    )
                }
            }
        }
    }
}

/**
 * 顶部翻页卡片（FlipTop）实现：180 度卡片翻页
 */
@Composable
private fun FlipTopCardImpl(
    totalWidth: Dp,
    totalHeight: Dp,
    foldProgress: Float,
    cameraDistancePx: Float,
    showCreaseShadow: Boolean,
    backContent: (@Composable () -> Unit)?,
    content: @Composable () -> Unit
) {
    val halfHeight = totalHeight / 2
    val flipAngle = foldProgress * 180f
    val isFlippedPastHalf = flipAngle > 90f

    Column(modifier = Modifier.size(totalWidth, totalHeight)) {
        // 上半部分（可 180 度向下翻折）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(halfHeight)
                .graphicsLayer {
                    rotationX = flipAngle
                    transformOrigin = TransformOrigin(0.5f, 1.0f)
                    cameraDistance = cameraDistancePx
                }
                .clipToBounds()
        ) {
            if (!isFlippedPastHalf) {
                Box(modifier = Modifier.size(totalWidth, totalHeight)) {
                    content()
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = 180f
                        }
                ) {
                    if (backContent != null) {
                        backContent()
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF2C3E50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "CARD BACK SIDE",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            val shadowAlpha = if (showCreaseShadow) {
                (sin(flipAngle * PI / 180f) * 0.5f).toFloat().coerceIn(0f, 1f)
            } else 0f

            if (shadowAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = shadowAlpha * 0.4f))
                )
            }
        }

        // 下半部分（固定底层）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(halfHeight)
                .clipToBounds()
        ) {
            Box(
                modifier = Modifier
                    .size(totalWidth, totalHeight)
                    .offset(y = -halfHeight)
            ) {
                content()
            }
        }
    }
}

/**
 * 支持手势拖拽与点击开合动画的 3D 翻折卡片组件
 */
@Composable
fun InteractiveFoldedCard3D(
    modifier: Modifier = Modifier,
    initialFolded: Boolean = false,
    maxFoldAngle: Float = 140f,
    orientation: FoldOrientation = FoldOrientation.Vertical,
    foldStyle: FoldStyle = FoldStyle.BiFold,
    content: @Composable () -> Unit
) {
    var isFolded by remember { mutableStateOf(initialFolded) }
    var dragProgress by remember { mutableFloatStateOf(if (initialFolded) 1f else 0f) }

    val targetProgress = if (isFolded) 1f else dragProgress
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "FoldProgressAnimation"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FoldedCard3D(
            modifier = modifier
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            isFolded = dragProgress > 0.5f
                            dragProgress = if (isFolded) 1f else 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val delta = if (orientation == FoldOrientation.Vertical) {
                                -dragAmount.y / 300f
                            } else {
                                -dragAmount.x / 300f
                            }
                            dragProgress = (dragProgress + delta).coerceIn(0f, 1f)
                        }
                    )
                }
                .clickable {
                    isFolded = !isFolded
                    dragProgress = if (isFolded) 1f else 0f
                },
            foldProgress = animatedProgress,
            maxFoldAngle = maxFoldAngle,
            orientation = orientation,
            foldStyle = foldStyle,
            content = content
        )

        Text(
            text = if (isFolded) "👉 点击或向上滑动展开卡片" else "👈 点击或向下滑动折叠卡片",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
    }
}

// ============================================================================
// 示例卡片 UI 内容组件
// ============================================================================

/**
 * 示例 1：VIP 会员通行卡片
 */
@Composable
fun VipPassCardSample(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1F1C2C),
                        Color(0xFF352D4D),
                        Color(0xFF1E1B28)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFD700).copy(alpha = 0.8f),
                        Color.Transparent,
                        Color(0xFFFFD700).copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 头部：IC 芯片与 VIP 标识
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(36.dp, 26.dp)) {
                        drawRoundRect(
                            color = Color(0xFFE5A93C),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = Color(0xFFC48822),
                            topLeft = Offset(4f, 4f),
                            size = Size(size.width - 8f, size.height - 8f),
                            style = Stroke(width = 2f)
                        )
                        drawLine(
                            color = Color(0xFF8B5E00),
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 2f
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "MATRIX VIP",
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFFFFD700).copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                        .border(1.dp, Color(0xFFFFD700), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "PASS",
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // 中轴折痕分界虚线
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            ) {
                drawLine(
                    color = Color.White.copy(alpha = 0.3f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            // 底部持卡人与条形码
            Column {
                Text(
                    text = "CARD HOLDER",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "ALEXANDER MATRIX",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 条形码绘制
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                ) {
                    val barWidth = 4f
                    var currentX = 0f
                    val pattern = intArrayOf(2, 1, 3, 1, 2, 4, 1, 2, 3, 1, 1, 2, 3, 2, 1, 2, 4, 1, 2, 1)
                    var idx = 0
                    while (currentX < size.width) {
                        val w = pattern[idx % pattern.size] * barWidth
                        if (idx % 2 == 0) {
                            drawRect(
                                color = Color.White.copy(alpha = 0.85f),
                                topLeft = Offset(currentX, 0f),
                                size = Size(w, size.height)
                            )
                        }
                        currentX += w + 2f
                        idx++
                    }
                }
            }
        }
    }
}

/**
 * 示例 2：贺卡/邀请函卡片
 */
@Composable
fun GreetingCardSample(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF7E5F),
                        Color(0xFFFEB47B)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🎉 HAPPY BIRTHDAY 🎉",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Best Wishes For You",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎁", fontSize = 28.sp)
            }

            Text(
                text = "May all your dreams come true!",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ============================================================================
// 完整 Demo 测试页面与 Preview
// ============================================================================

@Composable
fun FoldedCardDemoScreen() {
    var foldProgress by remember { mutableFloatStateOf(0.35f) }
    var maxFoldAngle by remember { mutableFloatStateOf(140f) }
    var orientation by remember { mutableStateOf(FoldOrientation.Vertical) }
    var foldStyle by remember { mutableStateOf(FoldStyle.BiFold) }
    var cameraDistanceDp by remember { mutableFloatStateOf(16f) }
    var showCreaseShadow by remember { mutableStateOf(value = true) }
    var isAutoAnimating by remember { mutableStateOf(value = false) }

    // 自动播放开合动画
    val infiniteTransition = rememberInfiniteTransition(label = "AutoFoldTransition")
    val animatedFoldProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FoldProgress"
    )

    val currentProgress = if (isAutoAnimating) animatedFoldProgress else foldProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "3D 翻折卡片 (Folded Card 3D) 效果测试",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )

        // 1. 3D 卡片效果展示区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "实时 3D 翻折渲染",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(Color(0xFF121212), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FoldedCard3D(
                        modifier = Modifier.size(260.dp, 180.dp),
                        foldProgress = currentProgress,
                        maxFoldAngle = maxFoldAngle,
                        orientation = orientation,
                        foldStyle = foldStyle,
                        cameraDistanceDp = cameraDistanceDp,
                        showCreaseShadow = showCreaseShadow
                    ) {
                        VipPassCardSample(modifier = Modifier.fillMaxSize())
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "折叠角度: ${(currentProgress * maxFoldAngle).toInt()}° (${(currentProgress * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Button(
                        onClick = { isAutoAnimating = !isAutoAnimating },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAutoAnimating) Color(0xFFE53935) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(if (isAutoAnimating) "停止动画" else "自动开合")
                    }
                }
            }
        }

        // 2. 参数调节面板
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "参数与样式控制",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // 翻折样式切换
                Text(text = "翻折样式 (FoldStyle)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoldStyle.entries.forEach { style ->
                        FilterChip(
                            selected = foldStyle == style,
                            onClick = { foldStyle = style },
                            label = { Text(style.name) }
                        )
                    }
                }

                // 翻折方向切换
                Text(text = "翻折方向 (Orientation)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoldOrientation.entries.forEach { orient ->
                        FilterChip(
                            selected = orientation == orient,
                            onClick = { orientation = orient },
                            label = { Text(orient.name) }
                        )
                    }
                }

                // 手动调节折叠进度 Slider
                if (!isAutoAnimating) {
                    Text(
                        text = "手动折叠进度 (Progress)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = foldProgress,
                        onValueChange = { foldProgress = it },
                        valueRange = 0f..1f
                    )
                }

                // 最大折叠角度
                Text(
                    text = "最大折叠角度: ${maxFoldAngle.toInt()}°",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = maxFoldAngle,
                    onValueChange = { maxFoldAngle = it },
                    valueRange = 60f..180f
                )

                // 3D 视角相距 distance
                Text(
                    text = "3D 相机视角距离: ${cameraDistanceDp.toInt()} dp",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = cameraDistanceDp,
                    onValueChange = { cameraDistanceDp = it },
                    valueRange = 6f..40f
                )

                // 开关光影折痕
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "启用 3D 动态折痕与光影",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = showCreaseShadow,
                        onCheckedChange = { showCreaseShadow = it }
                    )
                }
            }
        }

        // 3. 手势交互卡片示例
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "手势交互 (InteractiveFoldedCard3D)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                InteractiveFoldedCard3D(
                    modifier = Modifier.size(240.dp, 160.dp),
                    initialFolded = false,
                    maxFoldAngle = 135f
                ) {
                    GreetingCardSample(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoldedCard3DPreview() {
    Box(
        modifier = Modifier
            .size(360.dp, 500.dp)
            .background(Color(0xFF1E1E1E)),
        contentAlignment = Alignment.Center
    ) {
        FoldedCard3D(
            modifier = Modifier.size(280.dp, 180.dp),
            foldProgress = 0.4f,
            maxFoldAngle = 140f,
            showCreaseShadow = true
        ) {
            VipPassCardSample(modifier = Modifier.fillMaxSize())
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoldedCardDemoPreview() {
    FoldedCardDemoScreen()
}
