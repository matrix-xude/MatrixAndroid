package com.xxd.compose.ui.modifier

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 一个带有渐变吸顶效果的NestScroll
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParallaxCoordinatorLayoutSample() {
    val headerHeight = 260.dp // Header 展开总高度
    val minHeaderHeight = 56.dp // 折叠后保留的 Toolbar 高度

    val density = LocalDensity.current
    val headerHeightPx = with(density) { headerHeight.toPx() }
    val minHeaderHeightPx = with(density) { minHeaderHeight.toPx() }
    val maxScrollOffsetPx = headerHeightPx - minHeaderHeightPx

    // 状态：Header 当前偏移量 [ -maxScrollOffsetPx, 0f ]
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }

    // 核心计算：当前折叠进度（0.0f = 展开，1.0f = 完全折叠）
    val collapseProgress = (-headerOffsetPx / maxScrollOffsetPx).coerceIn(0f, 1f)

    // NestedScrollConnection 保持不变，控制偏移量
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                return if (delta < 0f && headerOffsetPx > -maxScrollOffsetPx) {
                    val prevOffset = headerOffsetPx
                    headerOffsetPx = (headerOffsetPx + delta).coerceIn(-maxScrollOffsetPx, 0f)
                    Offset(0f, headerOffsetPx - prevOffset)
                } else {
                    Offset.Zero
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val delta = available.y
                return if (delta > 0f && headerOffsetPx < 0f) {
                    val prevOffset = headerOffsetPx
                    headerOffsetPx = (headerOffsetPx + delta).coerceIn(-maxScrollOffsetPx, 0f)
                    Offset(0f, headerOffsetPx - prevOffset)
                } else {
                    Offset.Zero
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        // 1. 列表层
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(0, (headerHeightPx + headerOffsetPx).roundToInt())
                }
                .padding(bottom = minHeaderHeight)
        ) {
            items(50) { index ->
                Text(
                    text = "Item #$index (折叠联动测试)",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                HorizontalDivider(color = Color.LightGray)
            }
        }

        // 2. Header & Parallax 动画层
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .offset { IntOffset(0, headerOffsetPx.roundToInt()) }
                .clipToBounds() // 裁剪超出部分，保持视觉边缘干净
        ) {
            // 背景图 & 视差 (Parallax 2x慢速上移) 和缩放
            Image(
                painter = painterResource(id = R.drawable.compose_ic_launcher_background), // 替换成你的图片资源
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // 1. 视差位移：图片上移的速度只有 Header 整体的一半，产生空间深邃感
                        translationY = -headerOffsetPx * 0.4f
                        // 2. 缩放效果：滑动时轻微放大
                        val scale = 1f + (collapseProgress * 0.05f)
                        scaleX = scale
                        scaleY = scale
                    }
            )

            // 渐变蒙层（确保文字可见度）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.6f)
                            )
                        )
                    )
            )

            // 3. 大标题（随折叠逐渐淡出并缩小）
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 24.dp)
                    .graphicsLayer {
                        // Progress 到 0.8 时基本完全隐形，同时微弱上移
                        alpha = (1f - collapseProgress * 1.25f).coerceAtLeast(0f)
                        val scale = 1f - (collapseProgress * 0.15f)
                        scaleX = scale
                        scaleY = scale
                        translationY = -headerOffsetPx * 0.1f
                    }
            ) {
                Text(
                    text = "EXPLORING",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "National Parks",
                    fontSize = 32.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // 完全符合现代 edge-to-edge 的自定义常驻栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
//                    .statusBarsPadding() // 安全推到状态栏下方,当父布局不设置padding
                    .height(56.dp)       // 这里留出规整纯粹的 56dp 给标题
                    .padding(horizontal = 4.dp)
                    // Toolbar 固定不随折叠溢出屏幕：在 Header 自带位移相反方向做补偿
                    .offset { IntOffset(0, -headerOffsetPx.roundToInt()) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Text(
                    text = "Exploring National Parks",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.graphicsLayer {
                        alpha = ((collapseProgress - 0.8f) * 5f).coerceIn(0f, 1f)
                    }
                )
            }
        }
    }
}