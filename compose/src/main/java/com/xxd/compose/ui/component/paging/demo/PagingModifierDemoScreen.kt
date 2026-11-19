package com.xxd.compose.ui.component.paging.demo

import androidx.compose.foundation.background
import com.xxd.compose.ui.component.paging.LoadMoreEffect
import com.xxd.compose.ui.component.paging.LoadMoreState
import com.xxd.compose.ui.component.paging.LocalPagingUiConfig
import com.xxd.compose.ui.component.paging.PagingDefaults
import com.xxd.compose.ui.component.paging.PagingPlaceholderContainer
import com.xxd.compose.ui.component.paging.PagingUiConfig
import com.xxd.compose.ui.component.paging.loadMoreFooter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
 *    desc   : Demo 3：中层积木自由组合示例（不使用 PagingLazyColumn）
 *             演示如何以零侵入方式，直接在原生 LazyColumn 中按需拼装：
 *             1. LoadMoreEffect（预加载去重）
 *             2. LazyListScope.loadMoreFooter（分页 Footer）
 *             3. PagingPlaceholderContainer（支持 NestedScroll 的占位页）
 *             4. LocalPagingUiConfig（全局样式覆写）
 */
@Composable
fun PagingModifierDemoScreen() {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showEmpty by remember { mutableStateOf(false) }
    var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }
    var items by remember { mutableStateOf((1..18).map { "原生 LazyColumn 条目 #$it" }) }

    fun loadMore() {
        if (loadMoreState == LoadMoreState.Loading) return
        loadMoreState = LoadMoreState.Loading
        scope.launch {
            delay(800)
            val start = items.size + 1
            items = items + (start until start + 12).map { "原生 LazyColumn 条目 #$it" }
            loadMoreState = if (items.size >= 42) LoadMoreState.NoMore else LoadMoreState.Idle
        }
    }

    // 演示通过 CompositionLocal 全局覆写默认的 NoMore 文案
    val customGlobalConfig = remember {
        PagingUiConfig(
            footerNoMore = {
                PagingDefaults.FooterNoMore(text = "✨ 全局覆写：原生组合列表已全部加载完毕 ✨")
            }
        )
    }

    CompositionLocalProvider(LocalPagingUiConfig provides customGlobalConfig) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showEmpty,
                    onClick = { showEmpty = false },
                    label = { Text("原生列表(${items.size})") }
                )
                FilterChip(
                    selected = showEmpty,
                    onClick = { showEmpty = true },
                    label = { Text("占位容器") }
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        showEmpty = false
                        loadMoreState = LoadMoreState.Idle
                        items = (1..18).map { "原生 LazyColumn 条目 #$it" }
                    },
                    label = { Text("重置") }
                )
            }
            HorizontalDivider()

            if (showEmpty) {
                // 直接复用中层占位容器，天然支持 NestedScroll
                PagingPlaceholderContainer(modifier = Modifier.fillMaxSize()) {
                    PagingDefaults.PageEmpty(text = "中层积木组合：当前暂无数据")
                }
            } else {
                // 1. 挂载预加载去重 Effect
                LoadMoreEffect(
                    listState = listState,
                    loadMoreState = loadMoreState,
                    prefetchDistance = 3,
                    onLoadMore = { loadMore() }
                )

                // 2. 使用完全原生的 LazyColumn，自由添加自定义 Header / StickyHeader / 多布局
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState
                ) {
                    item(key = "header_banner") {
                        Text(
                            text = "原生 LazyColumn 自定义 Header（不依赖高层容器）",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(16.dp)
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
                    // 3. 一行追加分页 Footer
                    loadMoreFooter(
                        state = loadMoreState,
                        onRetry = { loadMore() }
                    )
                }
            }
        }
    }
}
