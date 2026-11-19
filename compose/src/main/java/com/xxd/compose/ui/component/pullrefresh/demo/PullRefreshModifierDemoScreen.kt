@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.component.pullrefresh.PullRefreshDefaults
import com.xxd.compose.ui.component.pullrefresh.followPullContent
import com.xxd.compose.ui.component.pullrefresh.followPullHeader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 3：中层 Modifier 自由组合示例（不使用 FollowPullRefreshBox）
 *             直接组合 Material3 官方 rememberPullToRefreshState + Modifier.pullToRefresh
 *             与中层 followPullContent / followPullHeader，实现高度自由的布局装配
 */
@Composable
fun PullRefreshModifierDemoScreen() {
    val scope = rememberCoroutineScope()
    val pullState = rememberPullToRefreshState()
    val threshold = PullRefreshDefaults.Threshold

    var isRefreshing by remember { mutableStateOf(false) }
    var refreshCount by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf((1..25).map { "Modifier 自由组合 · 条目 #$it" }) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = pullState,
                threshold = threshold,
                onRefresh = {
                    if (isRefreshing) return@pullToRefresh
                    isRefreshing = true
                    scope.launch {
                        delay(1000)
                        refreshCount++
                        items = (1..25).map { "Modifier 自由组合 (第 $refreshCount 次) · 条目 #$it" }
                        isRefreshing = false
                    }
                }
            )
    ) {
        // 1. 列表内容使用 followPullContent 跟随下移
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .followPullContent(state = pullState, threshold = threshold)
        ) {
            item(key = "tip_header") {
                Text(
                    text = "脱离 FollowPullRefreshBox，直接用官方 State + 中层 Modifier 组合",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(14.dp)
                )
            }
            items(items = items, key = { it }) { item ->
                Text(
                    text = item,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // 2. 刷新头使用 followPullHeader 紧贴内容顶部露出
        PullRefreshDefaults.ClassicHeader(
            state = pullState,
            isRefreshing = isRefreshing,
            pullText = "自由组合：下拉刷新",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .followPullHeader(state = pullState, threshold = threshold)
        )
    }
}
