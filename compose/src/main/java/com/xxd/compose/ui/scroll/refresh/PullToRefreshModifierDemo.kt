package com.xxd.compose.ui.scroll.refresh

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/10/14
 *    desc   : 使用 Modifier 实现的 PullToRefresh
 */
@Composable
fun PullToRefreshModifierDemo() {

    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val state = rememberPullToRefreshState()
    val headerHeight = 64.dp
    val headerHeightPx = with(LocalDensity.current) { headerHeight.toPx() }

    val contentOffset by animateFloatAsState(
        targetValue = if (isRefreshing) headerHeightPx else (state.distanceFraction * headerHeightPx),
        label = "OffsetAnim"
    )

    // 使用基础 Modifier.pullToRefresh 拦截滚动事件
    Column(
        modifier = Modifier
            .fillMaxSize()
            .pullToRefresh(
                state = state,
                isRefreshing = isRefreshing,
                onRefresh = {
                    coroutineScope.launch {
                        isRefreshing = true
                        delay(2000)
                        isRefreshing = false
                    }
                }
            )
            .graphicsLayer {
                // 将整根 Column 默认往上藏进屏幕外，下拉时平移露出来
                translationY = contentOffset - headerHeightPx
            }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(30) { index ->
                Text(
                    text = "Detail Item #$index",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                HorizontalDivider(color = Color.LightGray)
            }
        }
    }
}