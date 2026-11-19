package com.xxd.compose.ui.component.paging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 高层：开箱即用的分页列表容器 (Convenience Layout)
 *             整合三项核心能力：
 *             1. PageState 四态切换（Loading / Empty / Error / Content），占位页默认响应 NestedScroll
 *             2. 自动挂载 LoadMoreEffect 预加载去重监听
 *             3. 列表末尾自动挂载 loadMoreFooter（支持单页覆写与 LocalPagingUiConfig 全局覆写）
 */

@Composable
fun PagingLazyColumn(
    modifier: Modifier = Modifier,
    pageState: PageState = PageState.Content,
    loadMoreState: LoadMoreState = LoadMoreState.Idle,
    loadMoreEnabled: Boolean = true,
    listState: LazyListState = rememberLazyListState(),
    prefetchDistance: Int = 3,
    enableLoadMoreIfNotFullPage: Boolean = false,
    showNoMoreWhenNotFullPage: Boolean = false,
    onRetryPage: (() -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    loadingContent: (@Composable () -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    errorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    footerLoadingContent: (@Composable () -> Unit)? = null,
    footerErrorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    footerNoMoreContent: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val uiConfig = LocalPagingUiConfig.current

    when (pageState) {
        PageState.Loading -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (loadingContent ?: uiConfig.pageLoading).invoke()
            }
        }

        PageState.Empty -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (emptyContent ?: uiConfig.pageEmpty).invoke()
            }
        }

        is PageState.Error -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (errorContent ?: uiConfig.pageError).invoke(pageState.message, onRetryPage)
            }
        }

        PageState.Content -> {
            if (onLoadMore != null) {
                LoadMoreEffect(
                    listState = listState,
                    loadMoreState = loadMoreState,
                    enabled = loadMoreEnabled,
                    prefetchDistance = prefetchDistance,
                    enableLoadMoreIfNotFullPage = enableLoadMoreIfNotFullPage,
                    onLoadMore = onLoadMore
                )
            }

            // 使用 derivedStateOf 收敛是否满屏状态，避免滑动过程中高频重组
            val isFullPage by remember(listState) {
                derivedStateOf { listState.canScrollForward || listState.canScrollBackward }
            }

            LazyColumn(
                modifier = modifier,
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment
            ) {
                content()
                loadMoreFooter(
                    state = loadMoreState,
                    onRetry = if (loadMoreEnabled) onLoadMore else null,
                    showNoMore = showNoMoreWhenNotFullPage || isFullPage,
                    loadingContent = footerLoadingContent,
                    errorContent = footerErrorContent,
                    noMoreContent = footerNoMoreContent
                )
            }
        }
    }
}
