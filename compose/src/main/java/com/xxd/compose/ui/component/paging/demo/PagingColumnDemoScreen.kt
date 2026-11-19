package com.xxd.compose.ui.component.paging.demo

import androidx.compose.foundation.horizontalScroll
import com.xxd.compose.ui.component.paging.LoadMoreState
import com.xxd.compose.ui.component.paging.PageState
import com.xxd.compose.ui.component.paging.PagingLazyColumn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 1：高层 PagingLazyColumn 开箱即用示例
 *             展示默认 Material3 占位页、距底部 3 条自动预加载、防抖去重、以及失败重试
 */
@Composable
fun PagingColumnDemoScreen() {
    val scope = rememberCoroutineScope()
    var pageState by remember { mutableStateOf<PageState>(PageState.Content) }
    var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }
    var items by remember { mutableStateOf((1..20).map { "Paging Item #$it" }) }
    var triggerCount by remember { mutableIntStateOf(0) }
    var nextLoadShouldFail by remember { mutableStateOf(false) }

    fun loadNextPage() {
        if (loadMoreState == LoadMoreState.Loading) return
        loadMoreState = LoadMoreState.Loading
        triggerCount++
        scope.launch {
            delay(1000)
            if (nextLoadShouldFail) {
                nextLoadShouldFail = false
                loadMoreState = LoadMoreState.Error("网络抖动，点击 Footer 重试")
            } else {
                val start = items.size + 1
                val newItems = (start until start + 15).map { "Paging Item #$it" }
                items = items + newItems
                // 模拟最多 3 页（50 条）后没有更多数据
                loadMoreState = if (items.size >= 50) LoadMoreState.NoMore else LoadMoreState.Idle
            }
        }
    }

    fun resetData() {
        pageState = PageState.Content
        loadMoreState = LoadMoreState.Idle
        items = (1..20).map { "Paging Item #$it" }
        triggerCount = 0
        nextLoadShouldFail = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部状态调试条
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = pageState == PageState.Content,
                onClick = { pageState = PageState.Content },
                label = { Text("列表(${items.size})") }
            )
            FilterChip(
                selected = pageState == PageState.Loading,
                onClick = { pageState = PageState.Loading },
                label = { Text("首屏Loading") }
            )
            FilterChip(
                selected = pageState == PageState.Empty,
                onClick = { pageState = PageState.Empty },
                label = { Text("空页面") }
            )
            FilterChip(
                selected = pageState is PageState.Error,
                onClick = { pageState = PageState.Error("服务器开小差了") },
                label = { Text("首屏异常") }
            )
            FilterChip(
                selected = nextLoadShouldFail,
                onClick = { nextLoadShouldFail = !nextLoadShouldFail },
                label = { Text("下页失败") }
            )
            FilterChip(
                selected = false,
                onClick = { resetData() },
                label = { Text("重置") }
            )
        }

        Text(
            text = "预加载阈值: 距底 3 条 | 累计去重触发次数: $triggerCount | 状态: ${loadMoreState::class.simpleName}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        HorizontalDivider()

        PagingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            pageState = pageState,
            loadMoreState = loadMoreState,
            prefetchDistance = 3,
            onRetryPage = { resetData() },
            onLoadMore = { loadNextPage() }
        ) {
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
