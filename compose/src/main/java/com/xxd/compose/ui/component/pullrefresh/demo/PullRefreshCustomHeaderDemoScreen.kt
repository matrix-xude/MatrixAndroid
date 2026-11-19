@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.component.pullrefresh.FollowPullRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 2：自定义刷新头覆写示例
 *             展示如何根据 state.distanceFraction 实现带缩放与进度条的品牌定制刷新头
 */
@Composable
fun PullRefreshCustomHeaderDemoScreen() {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshCount by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf((1..25).map { "自定义刷新头 · 条目 #$it" }) }

    FollowPullRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (isRefreshing) return@FollowPullRefreshBox
            isRefreshing = true
            scope.launch {
                delay(1200)
                refreshCount++
                items = (1..25).map { "自定义刷新头 (第 $refreshCount 次) · 条目 #$it" }
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize(),
        threshold = 84.dp,
        // 单页覆写自定义刷新头
        header = { state, refreshing ->
            val isReady by remember(state) { derivedStateOf { state.distanceFraction >= 1f } }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = when {
                        refreshing -> "品牌动效 · 正在刷新数据..."
                        isReady -> "松手即可触发刷新 ✨"
                        else -> "继续下拉查看最新内容"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.graphicsLayer {
                        val scale = (0.85f + state.distanceFraction.coerceIn(0f, 1f) * 0.15f)
                        scaleX = scale
                        scaleY = scale
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (refreshing) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(
                        progress = { state.distanceFraction.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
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
    }
}
