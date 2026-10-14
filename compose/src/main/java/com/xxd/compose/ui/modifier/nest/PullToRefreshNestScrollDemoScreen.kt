package com.xxd.compose.ui.modifier.nest

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 官方方案：Material 3 PullToRefresh + NestedScroll
 *  *              Material 3 核心库 (建议 1.3.0 及以上版本, 直接包含在 bom 中即可)
 *  *              implementation "androidx.compose.material3:material3:1.3.1"
 */

@Composable
fun PullToRefreshNestScrollDemoScreen() {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            coroutineScope.launch {
                delay(2000.milliseconds)
                isRefreshing = false
            }
        },
        state = state,
        // 自定义 Indicator 插槽
        indicator = {
            CustomPullRefreshIndicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        },
        modifier = Modifier.fillMaxSize()
    ) {
        NestScrollDemoScreen()
    }
}

// 自定义指示器，下拉刷新的样式
@Composable
fun CustomPullRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    // 根据下拉距离 state.distanceFraction 控制位移
    // distanceFraction 超过 1.0 代表拉动距离已满足触发阈值
    val progress = state.distanceFraction.coerceIn(0f, 1.5f)

    Box(
        modifier = modifier
            .graphicsLayer {
                // 随着下拉向下平移指示器
                translationY = (progress * 80.dp.toPx()) - 48.dp.toPx()
                alpha = progress.coerceIn(0.2f, 1f)
            }
            .size(44.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isRefreshing) {
            // 刷新中的加载状态
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            // 下拉过程中的动态效果：根据下拉深度旋转与缩放
            val rotation = progress * 180f
            val scale = (0.5f + (progress * 0.5f)).coerceIn(0.5f, 1f)

            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "下拉刷新",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(24.dp)
                    .scale(scale)
                    .rotate(rotation)
            )
        }
    }
}