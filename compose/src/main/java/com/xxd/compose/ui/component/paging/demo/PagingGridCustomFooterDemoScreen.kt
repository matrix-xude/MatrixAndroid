package com.xxd.compose.ui.component.paging.demo

import androidx.compose.foundation.background
import com.xxd.compose.ui.component.paging.LoadMoreState
import com.xxd.compose.ui.component.paging.PageState
import com.xxd.compose.ui.component.paging.PagingLazyVerticalGrid
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 2：高层 PagingLazyVerticalGrid + 自定义 Footer / 自定义空态覆写示例
 *             验证：
 *             1. Grid 场景下 Footer 自动跨满整行 (GridItemSpan(maxLineSpan))
 *             2. 外部覆写 emptyContent / footerLoadingContent / footerErrorContent / footerNoMoreContent 时以外部为主
 */
@Composable
fun PagingGridCustomFooterDemoScreen() {
    val scope = rememberCoroutineScope()
    var pageState by remember { mutableStateOf<PageState>(PageState.Content) }
    var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }
    var cards by remember { mutableStateOf((1..16).map { "商品卡片 #$it" }) }
    var simulateErrorOnce by remember { mutableStateOf(true) }

    fun loadMoreCards() {
        if (loadMoreState == LoadMoreState.Loading) return
        loadMoreState = LoadMoreState.Loading
        scope.launch {
            delay(900)
            if (simulateErrorOnce) {
                simulateErrorOnce = false
                loadMoreState = LoadMoreState.Error("商品列表拉取超时")
            } else {
                val start = cards.size + 1
                cards = cards + (start until start + 12).map { "商品卡片 #$it" }
                loadMoreState = if (cards.size >= 40) LoadMoreState.NoMore else LoadMoreState.Idle
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = pageState == PageState.Content,
                onClick = { pageState = PageState.Content },
                label = { Text("2列网格(${cards.size})") }
            )
            FilterChip(
                selected = pageState == PageState.Empty,
                onClick = { pageState = PageState.Empty },
                label = { Text("自定义空态") }
            )
            FilterChip(
                selected = false,
                onClick = {
                    pageState = PageState.Content
                    loadMoreState = LoadMoreState.Idle
                    cards = (1..16).map { "商品卡片 #$it" }
                    simulateErrorOnce = true
                },
                label = { Text("重置") }
            )
        }
        HorizontalDivider()

        PagingLazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            pageState = pageState,
            loadMoreState = loadMoreState,
            prefetchDistance = 4,
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            onLoadMore = { loadMoreCards() },
            // 外部覆写空态页：优先级高于默认 Material3 实现
            emptyContent = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "空空如也 ~",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "这是通过 emptyContent 外部覆写的自定义空页面",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = { pageState = PageState.Content }) {
                        Text("恢复商品列表")
                    }
                }
            },
            // 外部覆写自定义 Loading Footer（自动跨 2 列）
            footerLoadingContent = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "自定义 Footer：正在拼命加载下一批商品...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            // 外部覆写自定义 Error Footer（卡片式重试）
            footerErrorContent = { message, onRetry ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .clickable { onRetry?.invoke() }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "自定义错误 Footer：${message ?: "加载失败"}（点我重试）",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            // 外部覆写自定义 NoMore Footer
            footerNoMoreContent = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.width(36.dp))
                    Text(
                        text = "  已展示全部 ${cards.size} 件商品  ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider(modifier = Modifier.width(36.dp))
                }
            }
        ) {
            items(items = cards, key = { it }) { title ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = title, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}
